package sigedan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import sigedan.dto.EstadoDTO;
import sigedan.util.Conexao;

public class EstadoDAO implements IDAO<EstadoDTO> {

	private static final String SELECT = "SELECT id_estado, nome, sigla FROM estado ";

	/**
	 * O id do estado é o código do IBGE, por isso é informado e não gerado.
	 * Se o estado já existir, apenas atualiza nome e sigla.
	 */
	@Override
	public int inserir(EstadoDTO estado) throws SQLException {
		String sql = "INSERT INTO estado (id_estado, nome, sigla) VALUES (?, ?, ?) "
				+ "ON DUPLICATE KEY UPDATE nome = VALUES(nome), sigla = VALUES(sigla)";
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, estado.getId());
			ps.setString(2, estado.getNome());
			ps.setString(3, estado.getSigla());
			ps.executeUpdate();
			return estado.getId();
		}
	}

	@Override
	public boolean atualizar(EstadoDTO estado) throws SQLException {
		String sql = "UPDATE estado SET nome = ?, sigla = ? WHERE id_estado = ?";
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, estado.getNome());
			ps.setString(2, estado.getSigla());
			ps.setInt(3, estado.getId());
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public boolean excluir(int id) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement("DELETE FROM estado WHERE id_estado = ?")) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public EstadoDTO buscarPorId(int id) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT + "WHERE id_estado = ?")) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? montar(rs) : null;
			}
		}
	}

	public EstadoDTO buscarPorSigla(String sigla) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT + "WHERE sigla = ?")) {
			ps.setString(1, sigla.toUpperCase());
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? montar(rs) : null;
			}
		}
	}

	@Override
	public List<EstadoDTO> listar() throws SQLException {
		List<EstadoDTO> lista = new ArrayList<EstadoDTO>();
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY nome");
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				lista.add(montar(rs));
			}
		}
		return lista;
	}

	private EstadoDTO montar(ResultSet rs) throws SQLException {
		EstadoDTO estado = new EstadoDTO();
		estado.setId(rs.getInt("id_estado"));
		estado.setNome(rs.getString("nome"));
		estado.setSigla(rs.getString("sigla"));
		return estado;
	}

}
