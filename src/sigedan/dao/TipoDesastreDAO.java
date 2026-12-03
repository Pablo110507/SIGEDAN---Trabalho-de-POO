package sigedan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import sigedan.dto.CategoriaDesastre;
import sigedan.dto.TipoDesastreDTO;
import sigedan.util.Conexao;

public class TipoDesastreDAO implements IDAO<TipoDesastreDTO> {

	private static final String SELECT = "SELECT id_tipo, nome, categoria FROM tipo_desastre ";

	@Override
	public int inserir(TipoDesastreDTO tipo) throws SQLException {
		String sql = "INSERT INTO tipo_desastre (nome, categoria) VALUES (?, ?)";
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, tipo.getNome());
			ps.setString(2, tipo.getCategoria().name());
			ps.executeUpdate();
			try (ResultSet rs = ps.getGeneratedKeys()) {
				return rs.next() ? rs.getInt(1) : 0;
			}
		}
	}

	@Override
	public boolean atualizar(TipoDesastreDTO tipo) throws SQLException {
		String sql = "UPDATE tipo_desastre SET nome = ?, categoria = ? WHERE id_tipo = ?";
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, tipo.getNome());
			ps.setString(2, tipo.getCategoria().name());
			ps.setInt(3, tipo.getId());
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public boolean excluir(int id) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement("DELETE FROM tipo_desastre WHERE id_tipo = ?")) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public TipoDesastreDTO buscarPorId(int id) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT + "WHERE id_tipo = ?")) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? montar(rs) : null;
			}
		}
	}

	public TipoDesastreDTO buscarPorNome(String nome) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT + "WHERE nome = ?")) {
			ps.setString(1, nome);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? montar(rs) : null;
			}
		}
	}

	@Override
	public List<TipoDesastreDTO> listar() throws SQLException {
		List<TipoDesastreDTO> lista = new ArrayList<TipoDesastreDTO>();
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY nome");
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				lista.add(montar(rs));
			}
		}
		return lista;
	}

	private TipoDesastreDTO montar(ResultSet rs) throws SQLException {
		TipoDesastreDTO tipo = new TipoDesastreDTO();
		tipo.setId(rs.getInt("id_tipo"));
		tipo.setNome(rs.getString("nome"));
		tipo.setCategoria(CategoriaDesastre.valueOf(rs.getString("categoria")));
		return tipo;
	}

}
