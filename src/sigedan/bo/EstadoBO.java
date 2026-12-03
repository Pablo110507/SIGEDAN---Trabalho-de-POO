package sigedan.bo;

import java.sql.SQLException;
import java.util.List;

import sigedan.dao.EstadoDAO;
import sigedan.dto.EstadoDTO;
import sigedan.util.SigedanException;

public class EstadoBO {

	private EstadoDAO dao = new EstadoDAO();

	public void cadastrar(EstadoDTO estado) throws SigedanException {
		if (estado.getId() <= 0) {
			throw new SigedanException("Informe o código IBGE do estado (ex.: 42).");
			//Se o código do estado for menor ou igual a zero.
			//lança o erro "Informe o código IBGE do estado (ex.: 42)."
		}
		if (estado.getNome() == null || estado.getNome().trim().isEmpty()) {
			throw new SigedanException("O nome do estado é obrigatório.");
			//Se o nome estiver vazio ou, tirando os espaços, não sobrar nada.
			//lança o erro "O nome do estado é obrigatório."
		}
		if (estado.getSigla() == null || estado.getSigla().trim().length() != 2) {
			throw new SigedanException("A sigla do estado deve ter 2 letras.");
			//Se a sigla estiver vazia ou, tirando os espaços, não tiver exatamente 2 letras.
			//lança o erro "A sigla do estado deve ter 2 letras."
		}
		estado.setNome(estado.getNome().trim());
		estado.setSigla(estado.getSigla().trim().toUpperCase());
		try {
			dao.inserir(estado);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao cadastrar estado: " + e.getMessage(), e);
		}
	}

	public List<EstadoDTO> listar() throws SigedanException {
		try {
			return dao.listar();
		} catch (SQLException e) {
			throw new SigedanException("Erro ao listar estados: " + e.getMessage(), e);
		}
	}

	public EstadoDTO buscarPorSigla(String sigla) throws SigedanException {
		try {
			return dao.buscarPorSigla(sigla);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao buscar estado: " + e.getMessage(), e);
		}
	}

}
