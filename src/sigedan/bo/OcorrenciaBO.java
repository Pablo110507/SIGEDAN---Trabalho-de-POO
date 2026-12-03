package sigedan.bo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import sigedan.dao.OcorrenciaDAO;
import sigedan.dto.CategoriaDesastre;
import sigedan.dto.EnchenteDTO;
import sigedan.dto.Gravidade;
import sigedan.dto.OcorrenciaDTO;
import sigedan.dto.TipoDesastreDTO;
import sigedan.util.SigedanException;

/**
 * Regras de negócio das ocorrências: valida os dados, calcula a gravidade
 * e só então chama o DAO(eu acho).
 */
public class OcorrenciaBO {

	private OcorrenciaDAO dao = new OcorrenciaDAO();

	/**
	 * Cria o objeto certo para o tipo escolhido: EnchenteDTO para desastres
	 * hidrológicos e OcorrenciaDTO para os outros.
	 */
	public OcorrenciaDTO criarOcorrencia(TipoDesastreDTO tipo) {
		OcorrenciaDTO ocorrencia;
		if (tipo.getCategoria() == CategoriaDesastre.HIDROLOGICO) {
			ocorrencia = new EnchenteDTO();
		} else {
			ocorrencia = new OcorrenciaDTO();
		}
		ocorrencia.setTipo(tipo);
		return ocorrencia;
	}

	public int cadastrar(OcorrenciaDTO o) throws SigedanException {
		validar(o);
		o.setGravidade(classificarGravidade(o));
		try {
			return dao.inserir(o);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao cadastrar ocorrência: " + e.getMessage(), e);
		}
	}

	public void atualizar(OcorrenciaDTO o) throws SigedanException {
		validar(o);
		o.setGravidade(classificarGravidade(o));
		try {
			if (!dao.atualizar(o)) {
				throw new SigedanException("Ocorrência " + o.getId() + " não encontrada.");
			}
		} catch (SQLException e) {
			throw new SigedanException("Erro ao atualizar ocorrência: " + e.getMessage(), e);
		}
	}

	public void excluir(int id) throws SigedanException {
		try {
			if (!dao.excluir(id)) {
				throw new SigedanException("Ocorrência " + id + " não encontrada.");
			}
		} catch (SQLException e) {
			throw new SigedanException("Erro ao excluir ocorrência: " + e.getMessage(), e);
		}
	}

	public OcorrenciaDTO buscarPorId(int id) throws SigedanException {
		try {
			return dao.buscarPorId(id);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao buscar ocorrência: " + e.getMessage(), e);
		}
	}

	public List<OcorrenciaDTO> listarUltimas(int limite) throws SigedanException {
		try {
			return dao.listarUltimas(limite);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao listar ocorrências: " + e.getMessage(), e);
		}
	}

	public List<OcorrenciaDTO> listarPorMunicipio(int idMunicipio) throws SigedanException {
		try {
			return dao.listarPorMunicipio(idMunicipio);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao listar ocorrências: " + e.getMessage(), e);
		}
	}

	/**
	 * Critério de gravidade adotado (da pra ajustar dps):
	 * CRITICA: 5+ mortos, 500+ desabrigados ou prejuízo de R$ 50 milhões ou mais;
	 * ALTA: 1+ morto, 100+ desabrigados ou prejuízo de R$ 10 milhões ou mais;
	 * MEDIA: 50+ desalojados ou prejuízo de R$ 1 milhão ou mais;
	 * BAIXA: casos mais leves.
	 */
	public Gravidade classificarGravidade(OcorrenciaDTO o) {
		double prejuizo = o.getPrejuizoTotal();
		if (o.getMortos() >= 5 || o.getDesabrigados() >= 500 || prejuizo >= 50000000) {
			return Gravidade.CRITICA;
		}
		if (o.getMortos() >= 1 || o.getDesabrigados() >= 100 || prejuizo >= 10000000) {
			return Gravidade.ALTA;
		}
		if (o.getDesalojados() >= 50 || prejuizo >= 1000000) {
			return Gravidade.MEDIA;
		}
		return Gravidade.BAIXA;
	}

	private void validar(OcorrenciaDTO o) throws SigedanException {
		if (o.getMunicipio() == null) {
			throw new SigedanException("O município é obrigatório.");
			//Se o município estiver vazio.
			//lança o erro "O município é obrigatório."
		}
		if (o.getTipo() == null) {
			throw new SigedanException("O tipo de desastre é obrigatório.");
			//Se o tipo de desastre estiver vazio.
			//lança o erro "O tipo de desastre é obrigatório."
		}
		if (o.getData() == null) {
			throw new SigedanException("A data da ocorrência é obrigatória.");
			//Se a data estiver vazia.
			//lança o erro "A data da ocorrência é obrigatória."
		}
		if (o.getData().isAfter(LocalDate.now())) {
			throw new SigedanException("A data da ocorrência não pode ser futura.");
			//Se a data for depois de hoje.
			//lança o erro "A data da ocorrência não pode ser futura."	
		}
		if (o.getMortos() < 0 || o.getFeridos() < 0 || o.getDesalojados() < 0 || o.getDesabrigados() < 0) {
			throw new SigedanException("As quantidades de pessoas não podem ser negativas.");
			//Se mortos, feridos, desalojados ou desabrigados for menor que 0.
			//lança o erro "As quantidades de pessoas não podem ser negativas."
		}
		if (o.getPrejuizoPublico() < 0 || o.getPrejuizoPrivado() < 0) {
			throw new SigedanException("Os prejuízos não podem ser negativos.");
			//Se o prejuízo público ou o privado for menor que 0.
			//lança o erro "Os prejuízos não podem ser negativos."
		}
		if (o instanceof EnchenteDTO) {
			EnchenteDTO enchente = (EnchenteDTO) o;
			//Se a chuva foi preenchida e for menor que 0 ou maior que 1500.
			//lança o erro "A precipitação deve estar entre 0 e 1500 mm."
			if (enchente.getPrecipitacaoMm() != null
					&& (enchente.getPrecipitacaoMm() < 0 || enchente.getPrecipitacaoMm() > 1500)) {
				throw new SigedanException("A precipitação deve estar entre 0 e 1500 mm.");
				//Se o nível do rio foi preenchido e for menor que 0 ou maior que 30.
				//lança o erro "O nível do rio deve estar entre 0 e 30 metros."
			}
			if (enchente.getNivelRioM() != null && (enchente.getNivelRioM() < 0 || enchente.getNivelRioM() > 30)) {
				throw new SigedanException("O nível do rio deve estar entre 0 e 30 metros.");
			}
		}
	}

}
