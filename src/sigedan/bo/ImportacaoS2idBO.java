package sigedan.bo;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import sigedan.dao.EstadoDAO;
import sigedan.dao.MunicipioDAO;
import sigedan.dao.OcorrenciaDAO;
import sigedan.dto.CategoriaDesastre;
import sigedan.dto.EstadoDTO;
import sigedan.dto.FonteDadosDTO;
import sigedan.dto.MunicipioDTO;
import sigedan.dto.OcorrenciaDTO;
import sigedan.dto.RegistroS2idDTO;
import sigedan.dto.ResumoImportacaoDTO;
import sigedan.dto.TipoDesastreDTO;
import sigedan.integracao.LeitorS2idCsv;
import sigedan.util.SigedanException;

/**
 * Importa para o banco as ocorrências do arquivo do S2iD (Defesa Civil
 * Nacional). O BO decide o que entra (só os tipos de desastre do sistema),
 * converte o código COBRADE em tipo de desastre e calcula a gravidade.
 */
public class ImportacaoS2idBO {

	public static final String NOME_FONTE = "S2iD (Defesa Civil Nacional)";
	private static final int ANO_MINIMO = 1991;
	// um evento com mais mortos que isso no arquivo é tratado como erro de digitação na origem
	private static final int LIMITE_MORTOS = 1000;

	private LeitorS2idCsv leitor = new LeitorS2idCsv();
	private FonteDadosBO fonteBO = new FonteDadosBO();
	private TipoDesastreBO tipoBO = new TipoDesastreBO();
	private OcorrenciaBO ocorrenciaBO = new OcorrenciaBO();
	private EstadoDAO estadoDAO = new EstadoDAO();
	private MunicipioDAO municipioDAO = new MunicipioDAO();
	private OcorrenciaDAO ocorrenciaDAO = new OcorrenciaDAO();

	/**
	 * Importa o arquivo. Se a sigla for informada, só importa aquele estado.
	 * Importar de novo substitui o que já veio do S2iD (não duplica).
	 */
	public ResumoImportacaoDTO importar(File arquivo, String sigla) throws SigedanException {
		String filtro = (sigla == null || sigla.trim().isEmpty()) ? null : sigla.trim().toUpperCase();
		List<RegistroS2idDTO> registros = leitor.ler(arquivo);

		ResumoImportacaoDTO resumo = new ResumoImportacaoDTO();
		FonteDadosDTO fonte = fonteBO.obterOuCriar(NOME_FONTE, "https://s2id.mi.gov.br");
		Map<String, TipoDesastreDTO> tipos = new HashMap<String, TipoDesastreDTO>();
		List<OcorrenciaDTO> ocorrencias = new ArrayList<OcorrenciaDTO>();

		try {
			Map<String, EstadoDTO> estados = new HashMap<String, EstadoDTO>();
			for (EstadoDTO e : estadoDAO.listar()) {
				estados.put(e.getSigla(), e);
			}
			if (estados.isEmpty()) {
				throw new SigedanException("Importe os estados antes (Integrações > opção 1).");
			}
			if (filtro != null && !estados.containsKey(filtro)) {
				throw new SigedanException("Estado " + filtro + " não encontrado.");
			}
			Set<Integer> codigos = municipioDAO.listarCodigos();

			for (RegistroS2idDTO r : registros) {
				if (filtro != null && !filtro.equals(r.getUf())) {
					continue;
				}
				resumo.setLinhasLidas(resumo.getLinhasLidas() + 1);

				if (r.getData() == null || r.getData().getYear() < ANO_MINIMO || r.getCodigoIbge() == 0
						|| !estados.containsKey(r.getUf())) {
					resumo.setSemDataOuCodigo(resumo.getSemDataOuCodigo() + 1);
					continue;
				}
				String[] regra = classificarCobrade(r.getCobrade());
				if (regra == null) {
					resumo.setTipoIgnorado(resumo.getTipoIgnorado() + 1);
					continue;
				}
				TipoDesastreDTO tipo = tipos.get(regra[0]);
				if (tipo == null) {
					tipo = tipoBO.obterOuCriar(regra[0], CategoriaDesastre.valueOf(regra[1]));
					tipos.put(regra[0], tipo);
				}
				if (!codigos.contains(r.getCodigoIbge())) {
					MunicipioDTO novo = new MunicipioDTO();
					novo.setId(r.getCodigoIbge());
					novo.setNome(r.getMunicipio());
					novo.setEstado(estados.get(r.getUf()));
					municipioDAO.inserir(novo);
					codigos.add(r.getCodigoIbge());
					resumo.setMunicipiosCriados(resumo.getMunicipiosCriados() + 1);
				}
				ocorrencias.add(montarOcorrencia(r, tipo, fonte, resumo));
			}

			resumo.setRemovidasAntes(ocorrenciaDAO.excluirPorFonte(fonte.getId(), filtro));
			resumo.setGravadas(ocorrenciaDAO.inserirLote(ocorrencias));
		} catch (SQLException e) {
			throw new SigedanException("Erro ao importar ocorrências: " + e.getMessage(), e);
		}
		return resumo;
	}

	/**
	 * Converte o código COBRADE (classificação oficial de desastres) em {nome do
	 * tipo, categoria}. Retorna null para os tipos que o sistema não trata
	 * (epidemias, incêndios, desastres tecnológicos...).
	 */
	public String[] classificarCobrade(String cobrade) {
		if (cobrade == null) {
			return null;
		}
		if (cobrade.equals("12100")) {
			return new String[] { "Inundação", "HIDROLOGICO" };
		}
		if (cobrade.equals("12200")) {
			return new String[] { "Enxurrada", "HIDROLOGICO" };
		}
		if (cobrade.equals("12300")) {
			return new String[] { "Alagamento", "HIDROLOGICO" };
		}
		if (cobrade.startsWith("113")) {
			return new String[] { "Deslizamento", "GEOLOGICO" };
		}
		if (cobrade.equals("13211") || cobrade.equals("13215")) {
			return new String[] { "Vendaval", "METEOROLOGICO" };
		}
		if (cobrade.equals("13213")) {
			return new String[] { "Granizo", "METEOROLOGICO" };
		}
		if (cobrade.equals("13214")) {
			return new String[] { "Chuvas intensas", "METEOROLOGICO" };
		}
		if (cobrade.equals("14110") || cobrade.equals("14120")) {
			return new String[] { "Estiagem", "CLIMATOLOGICO" };
		}
		return null;
	}

	private OcorrenciaDTO montarOcorrencia(RegistroS2idDTO r, TipoDesastreDTO tipo, FonteDadosDTO fonte,
			ResumoImportacaoDTO resumo) {
		MunicipioDTO municipio = new MunicipioDTO();
		municipio.setId(r.getCodigoIbge());

		OcorrenciaDTO o = ocorrenciaBO.criarOcorrencia(tipo);
		o.setMunicipio(municipio);
		o.setFonte(fonte);
		o.setData(r.getData());
		int mortos = r.getMortos();
		if (mortos < 0 || mortos > LIMITE_MORTOS) {
			mortos = 0;
			resumo.setMortosSuspeitos(resumo.getMortosSuspeitos() + 1);
		}
		o.setMortos(mortos);
		o.setObservacao("S2iD " + r.getProtocolo() + " (" + r.getStatus() + ")");
		o.setGravidade(ocorrenciaBO.classificarGravidade(o));
		return o;
	}

}
