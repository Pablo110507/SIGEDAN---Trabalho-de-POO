package sigedan.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Contrato comum de todos os DAOs de cadastro (CRUD).
 */
public interface IDAO<T> {

	int inserir(T obj) throws SQLException;

	boolean atualizar(T obj) throws SQLException;

	boolean excluir(int id) throws SQLException;

	T buscarPorId(int id) throws SQLException;

	List<T> listar() throws SQLException;

}
