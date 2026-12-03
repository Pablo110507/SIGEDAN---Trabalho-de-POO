package sigedan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import sigedan.dto.FonteDadosDTO;
import sigedan.util.Conexao;

public class FonteDadosDAO implements IDAO<FonteDadosDTO> {

	private static final String SELECT = "SELECT id_fonte, nome, url FROM fonte_dados ";

	@Override
	public int inserir(FonteDadosDTO fonte) throws SQLException {
		String sql = "INSERT INTO fonte_dados (nome, url) VALUES (?, ?)";
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, fonte.getNome());
			ps.setString(2, fonte.getUrl());
			ps.executeUpdate();
			try (ResultSet rs = ps.getGeneratedKeys()) {
				return rs.next() ? rs.getInt(1) : 0;
			}
		}
	}

	@Override
	public boolean atualizar(FonteDadosDTO fonte) throws SQLException {
		String sql = "UPDATE fonte_dados SET nome = ?, url = ? WHERE id_fonte = ?";
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, fonte.getNome());
			ps.setString(2, fonte.getUrl());
			ps.setInt(3, fonte.getId());
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public boolean excluir(int id) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement("DELETE FROM fonte_dados WHERE id_fonte = ?")) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public FonteDadosDTO buscarPorId(int id) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT + "WHERE id_fonte = ?")) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? montar(rs) : null;
			}
		}
	}

	public FonteDadosDTO buscarPorNome(String nome) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT + "WHERE nome = ?")) {
			ps.setString(1, nome);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? montar(rs) : null;
			}
		}
	}

	@Override
	public List<FonteDadosDTO> listar() throws SQLException {
		List<FonteDadosDTO> lista = new ArrayList<FonteDadosDTO>();
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY nome");
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				lista.add(montar(rs));
			}
		}
		return lista;
	}

	private FonteDadosDTO montar(ResultSet rs) throws SQLException {
		FonteDadosDTO fonte = new FonteDadosDTO();
		fonte.setId(rs.getInt("id_fonte"));
		fonte.setNome(rs.getString("nome"));
		fonte.setUrl(rs.getString("url"));
		return fonte;
	}

}
