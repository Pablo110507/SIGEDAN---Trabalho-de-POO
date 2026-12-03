package sigedan.bo;

import java.sql.SQLException;
import java.util.List;

import sigedan.dao.TipoDesastreDAO;
import sigedan.dto.CategoriaDesastre;
import sigedan.dto.TipoDesastreDTO;
import sigedan.util.SigedanException;

public class TipoDesastreBO {

	private TipoDesastreDAO dao = new TipoDesastreDAO();

	public int cadastrar(TipoDesastreDTO tipo) throws SigedanException {
		if (tipo.getNome() == null || tipo.getNome().trim().isEmpty()) {
			throw new SigedanException("O nome do tipo de desastre é obrigatório.");
			//Se o nome do tipo estiver vazio ou, tirando os espaços, não sobrar nada.
			//lança o erro "O nome do tipo de desastre é obrigatório."
		}
		//Se a categoria estiver vazia.
		//lança o erro "A categoria do tipo de desastre é obrigatória."
		if (tipo.getCategoria() == null) {
			throw new SigedanException("A categoria do tipo de desastre é obrigatória.");
			//Tenta gravar o tipo. Se o banco der erro, cai no catch lá embaixo.
		}
		try {
			if (dao.buscarPorNome(tipo.getNome().trim()) != null) {
				throw new SigedanException("Já existe o tipo " + tipo.getNome() + ".");
			}
			tipo.setNome(tipo.getNome().trim());
			return dao.inserir(tipo);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao cadastrar tipo: " + e.getMessage(), e);
		}
	}

	public List<TipoDesastreDTO> listar() throws SigedanException {
		try {
			return dao.listar();
		} catch (SQLException e) {
			throw new SigedanException("Erro ao listar tipos: " + e.getMessage(), e);
		}
	}

	public TipoDesastreDTO buscarPorId(int id) throws SigedanException {
		try {
			return dao.buscarPorId(id);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao buscar tipo: " + e.getMessage(), e);
		}
	}

	/** Cadastra os tipos mais comuns que ainda não existirem. Retorna quantos foram criados. */
	public int cadastrarTiposPadrao() throws SigedanException {
		String[] nomes = { "Enchente", "Inundação", "Enxurrada", "Alagamento", "Deslizamento", "Vendaval",
				"Granizo", "Estiagem" };
		CategoriaDesastre[] categorias = { CategoriaDesastre.HIDROLOGICO, CategoriaDesastre.HIDROLOGICO,
				CategoriaDesastre.HIDROLOGICO, CategoriaDesastre.HIDROLOGICO, CategoriaDesastre.GEOLOGICO,
				CategoriaDesastre.METEOROLOGICO, CategoriaDesastre.METEOROLOGICO,
				CategoriaDesastre.CLIMATOLOGICO };
		int criados = 0;
		try {
			for (int i = 0; i < nomes.length; i++) {
				if (dao.buscarPorNome(nomes[i]) == null) {
					TipoDesastreDTO tipo = new TipoDesastreDTO();
					tipo.setNome(nomes[i]);
					tipo.setCategoria(categorias[i]);
					dao.inserir(tipo);
					criados++;
				}
			}
		} catch (SQLException e) {
			throw new SigedanException("Erro ao cadastrar tipos padrão: " + e.getMessage(), e);
		}
		return criados;
	}


	/** Devolve o tipo com esse nome; se ainda não existir, cadastra com a categoria informada. */
	public TipoDesastreDTO obterOuCriar(String nome, CategoriaDesastre categoria) throws SigedanException {
		try {
			TipoDesastreDTO tipo = dao.buscarPorNome(nome);
			if (tipo == null) {
				tipo = new TipoDesastreDTO();
				tipo.setNome(nome);
				tipo.setCategoria(categoria);
				tipo.setId(dao.inserir(tipo));
			}
			return tipo;
		} catch (SQLException e) {
			throw new SigedanException("Erro ao obter tipo de desastre: " + e.getMessage(), e);
		}
	}

}
