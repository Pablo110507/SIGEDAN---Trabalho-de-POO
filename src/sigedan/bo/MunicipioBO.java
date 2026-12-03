package sigedan.bo;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import sigedan.dao.MunicipioDAO;
import sigedan.dto.MunicipioDTO;
import sigedan.util.SigedanException;

public class MunicipioBO {

	public static final String ALTO_VALE = "Alto Vale do Itajaí";

	// lista fixa dos 28 municipios considerados nesse trabalho
	public static final List<String> MUNICIPIOS_ALTO_VALE = Arrays.asList("Agrolândia", "Agronômica", "Atalanta",
			"Aurora", "Braço do Trombudo", "Chapadão do Lageado", "Dona Emma", "Ibirama", "Imbuia", "Ituporanga",
			"José Boiteux", "Laurentino", "Lontras", "Mirim Doce", "Petrolândia", "Pouso Redondo",
			"Presidente Getúlio", "Presidente Nereu", "Rio do Campo", "Rio do Oeste", "Rio do Sul", "Salete",
			"Santa Terezinha", "Taió", "Trombudo Central", "Vidal Ramos", "Vitor Meireles", "Witmarsum");

	private MunicipioDAO dao = new MunicipioDAO();

	public void cadastrar(MunicipioDTO m) throws SigedanException {
		if (m.getId() <= 0) {
			throw new SigedanException("Informe o código IBGE do município.");
			//Se o código IBGE for menor ou igual a zero.
			//lança o erro "Informe o código IBGE do município."
		}
		if (m.getNome() == null || m.getNome().trim().isEmpty()) {
			throw new SigedanException("O nome do município é obrigatório.");
			//Se o nome estiver vazio ou, tirando os espaços, não sobrar nada.
			//gera o erro "O nome do município é obrigatório."
		}
		if (m.getEstado() == null) {
			throw new SigedanException("O estado do município é obrigatório.");
			//Se o município não tiver estado.
			//lança o erro "O estado do município é obrigatório."
		}
		validarCoordenadas(m.getLatitude(), m.getLongitude());
		m.setNome(m.getNome().trim());
		try {
			dao.inserir(m);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao cadastrar município: " + e.getMessage(), e);
		}
	}

	/** Atualiza região e coordenadas de um município já cadastrado. */
	public void atualizarRegiaoECoordenadas(MunicipioDTO m) throws SigedanException {
		validarCoordenadas(m.getLatitude(), m.getLongitude());
		try {
			//Se o DAO não atualizou nenhuma linha (o município não existe).
			//lança o erro "Município não encontrado."
			if (!dao.atualizar(m)) {
				throw new SigedanException("Município não encontrado.");
			}
		} catch (SQLException e) {
			throw new SigedanException("Erro ao atualizar município: " + e.getMessage(), e);
		}
	}

	public MunicipioDTO buscarPorId(int id) throws SigedanException {
		try {
			return dao.buscarPorId(id);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao buscar município: " + e.getMessage(), e);
		}
	}

	public List<MunicipioDTO> buscarPorNome(String texto) throws SigedanException {
		try {
			return dao.buscarPorNome(texto);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao buscar município: " + e.getMessage(), e);
		}
	}

	public List<MunicipioDTO> listarPorEstado(String sigla) throws SigedanException {
		try {
			return dao.listarPorEstado(sigla);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao listar municípios: " + e.getMessage(), e);
		}
	}

	public List<MunicipioDTO> listarPorRegiao(String regiao) throws SigedanException {
		try {
			return dao.listarPorRegiao(regiao);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao listar municípios: " + e.getMessage(), e);
		}
	}

	public static boolean pertenceAoAltoVale(String nomeMunicipio) {
		return MUNICIPIOS_ALTO_VALE.contains(nomeMunicipio);
	}

	private void validarCoordenadas(Double latitude, Double longitude) throws SigedanException {
		if (latitude != null && (latitude < -90 || latitude > 90)) {
			throw new SigedanException("Latitude deve estar entre -90 e 90.");
			//Se a latitude foi preenchida e for menor que -90 ou maior que 90.
			//lança o erro "Latitude deve estar entre -90 e 90."
		}
		if (longitude != null && (longitude < -180 || longitude > 180)) {
			throw new SigedanException("Longitude deve estar entre -180 e 180.");
			//Se a longitude foi preenchida e for menor que -180 ou maior que 180.
			//lança o erro "Longitude deve estar entre -180 e 180."
		}
	}

}
