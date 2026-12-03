package sigedan.bo;

import java.sql.SQLException;
import java.util.List;

import sigedan.dao.FonteDadosDAO;
import sigedan.dto.FonteDadosDTO;
import sigedan.util.SigedanException;

public class FonteDadosBO {

	private FonteDadosDAO dao = new FonteDadosDAO();

	public int cadastrar(FonteDadosDTO fonte) throws SigedanException {
		if (fonte.getNome() == null || fonte.getNome().trim().isEmpty()) {
			throw new SigedanException("O nome da fonte é obrigatório.");
			//Se o nome da fonte estiver vazio ou, tirando os espaços, não sobrar nada.
			//lança o erro "O nome da fonte é obrigatório."
		}
		try {
			if (dao.buscarPorNome(fonte.getNome().trim()) != null) {
				throw new SigedanException("Já existe uma fonte com o nome " + fonte.getNome() + ".");
			}
			fonte.setNome(fonte.getNome().trim());
			return dao.inserir(fonte);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao cadastrar fonte: " + e.getMessage(), e);
		}
	}

	public List<FonteDadosDTO> listar() throws SigedanException {
		try {
			return dao.listar();
		} catch (SQLException e) {
			throw new SigedanException("Erro ao listar fontes: " + e.getMessage(), e);
		}
	}

	public FonteDadosDTO buscarPorId(int id) throws SigedanException {
		try {
			return dao.buscarPorId(id);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao buscar fonte: " + e.getMessage(), e);
		}
	}

	/** Retorna a fonte com esse nome; se ainda não existir, cadastra. */
	public FonteDadosDTO obterOuCriar(String nome, String url) throws SigedanException {
		try {
			FonteDadosDTO fonte = dao.buscarPorNome(nome);
			if (fonte == null) {
				fonte = new FonteDadosDTO();
				fonte.setNome(nome);
				fonte.setUrl(url);
				fonte.setId(dao.inserir(fonte));
			}
			return fonte;
		} catch (SQLException e) {
			throw new SigedanException("Erro ao obter fonte: " + e.getMessage(), e);
		}
	}

}
