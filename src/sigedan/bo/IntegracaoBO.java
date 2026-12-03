package sigedan.bo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import sigedan.dao.DadoClimaticoDAO;
import sigedan.dao.EstadoDAO;
import sigedan.dao.MunicipioDAO;
import sigedan.dto.DadoClimaticoDTO;
import sigedan.dto.EstadoDTO;
import sigedan.dto.FonteDadosDTO;
import sigedan.dto.MunicipioDTO;
import sigedan.integracao.IbgeApi;
import sigedan.integracao.OpenMeteoApi;
import sigedan.util.SigedanException;

/**
 * Coleta dados de fontes externas (IBGE e Open-Meteo) e no MySQL. Os dados
 * externos são processados aqui, em Java, antes de ir para o banco.
 */
public class IntegracaoBO {

	private IbgeApi ibge = new IbgeApi();
	private OpenMeteoApi openMeteo = new OpenMeteoApi();
	private EstadoDAO estadoDAO = new EstadoDAO();
	private MunicipioDAO municipioDAO = new MunicipioDAO();
	private DadoClimaticoDAO dadoClimaticoDAO = new DadoClimaticoDAO();
	private FonteDadosBO fonteBO = new FonteDadosBO();

	/** Importa os 27 estados do IBGE. Retorna quantos foram gravados. */
	public int importarEstados() throws SigedanException {
		List<EstadoDTO> estados = ibge.buscarEstados();
		try {
			for (EstadoDTO estado : estados) {
				estadoDAO.inserir(estado);
				// Procura o estado pela sigla (ex.: SC).
				// Se ele não estiver no banco, lança o erro "Estado ... não cadastrado. Importe
				// os estados primeiro."
			}
		} catch (SQLException e) {
			throw new SigedanException("Erro ao gravar estados: " + e.getMessage(), e);
		}
		return estados.size();
	}

	/**
	 * Importa os municípios de um estado. Em Santa Catarina, marca automaticamente
	 * os municípios do Alto Vale do Itajaí.
	 */
	public int importarMunicipios(String sigla) throws SigedanException {
		try {
			EstadoDTO estado = estadoDAO.buscarPorSigla(sigla);
			if (estado == null) {
				throw new SigedanException("Estado " + sigla + " não cadastrado. Importe os estados primeiro.");
			}
			List<MunicipioDTO> municipios = ibge.buscarMunicipios(estado);
			for (MunicipioDTO m : municipios) {
				if (estado.getSigla().equals("SC") && MunicipioBO.pertenceAoAltoVale(m.getNome())) {
					m.setRegiao(MunicipioBO.ALTO_VALE);
				}
				municipioDAO.inserir(m);
			}
			return municipios.size();
		} catch (SQLException e) {
			throw new SigedanException("Erro ao gravar municípios: " + e.getMessage(), e);
		}
	}

	/**
	 * Busca latitude/longitude (Open-Meteo) dos municípios da região que ainda não
	 * têm.
	 */
	public int buscarCoordenadas(String regiao) throws SigedanException {
		int encontrados = 0;
		try {
			for (MunicipioDTO m : municipioDAO.listarPorRegiao(regiao)) {
				if (m.getLatitude() != null && m.getLongitude() != null) {
					continue;
				}
				double[] coordenadas = openMeteo.buscarCoordenadas(m.getNome(), m.getEstado().getNome());
				if (coordenadas == null) {
					System.out.println("  não encontrado: " + m.getNome() + " (informe manualmente nos Cadastros)");
				} else {
					m.setLatitude(coordenadas[0]);
					m.setLongitude(coordenadas[1]);
					municipioDAO.atualizar(m);
					encontrados++;
					System.out.println("  " + m.getNome() + ": " + coordenadas[0] + ", " + coordenadas[1]);
				}
				pausar(300); // Isso aqui cria uma espera de 0,3 segundos antes do próximo, para não
							// sobrecarregar a API.

			}
		} catch (SQLException e) {
			throw new SigedanException("Erro ao gravar coordenadas: " + e.getMessage(), e);
		}
		return encontrados;
	}

	/**
	 * Importa a chuva diária histórica (Open-Meteo) dos municípios da região que já
	 * têm coordenadas. Retorna o total de medições gravadas.
	 */
	public int importarChuva(String regiao, int anoInicial, int anoFinal) throws SigedanException {
		if (anoInicial < 1940 || anoFinal < anoInicial) {
			throw new SigedanException("Período inválido (a Open-Meteo tem dados a partir de 1940).");
			// Se o ano inicial for antes de 1940 ou o ano final for antes do inicial.
			// lança o erro "Período inválido (a Open-Meteo tem dados a partir de 1940)
		}
		LocalDate inicio = LocalDate.of(anoInicial, 1, 1);
		LocalDate fim = LocalDate.of(anoFinal, 12, 31);
		LocalDate limite = LocalDate.now().minusDays(7); // dados muito recentes ainda não estão disponíveis
		if (fim.isAfter(limite)) {
			fim = limite;
			//Se mesmo assim o início ficar depois do fim.
			//lança o erro "O período informado ainda não tem dados disponíveis."
		}
		if (inicio.isAfter(fim)) {
			throw new SigedanException("O período informado ainda não tem dados disponíveis.");
		}

		FonteDadosDTO fonte = fonteBO.obterOuCriar("Open-Meteo", "https://open-meteo.com");
		int total = 0;
		try {
			for (MunicipioDTO m : municipioDAO.listarPorRegiao(regiao)) {
				if (m.getLatitude() == null || m.getLongitude() == null) {
					System.out.println("  sem coordenadas, ignorado: " + m.getNome());
					continue;
				}
				try {
					List<DadoClimaticoDTO> dados = openMeteo.buscarPrecipitacao(m.getLatitude(), m.getLongitude(),
							inicio, fim);
					for (DadoClimaticoDTO d : dados) {
						d.setMunicipio(m);
						d.setFonte(fonte);
					}
					total += dadoClimaticoDAO.inserirLote(dados);
					System.out.println("  " + m.getNome() + ": " + dados.size() + " dias");
				} catch (SigedanException e) {
					System.out.println("  falhou em " + m.getNome() + ": " + e.getMessage());
				}
				pausar(600);// Isso aqui cria uma espera de 0,6 segundos antes do próximo, para não
				// sobrecarregar a API.

			}
		} catch (SQLException e) {
			throw new SigedanException("Erro ao gravar dados climáticos: " + e.getMessage(), e);
		}
		return total;
	}

	private void pausar(int milissegundos) {
		try {
			Thread.sleep(milissegundos);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

}
