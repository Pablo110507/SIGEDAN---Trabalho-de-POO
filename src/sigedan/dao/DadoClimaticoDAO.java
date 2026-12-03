package sigedan.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import sigedan.dto.DadoClimaticoDTO;
import sigedan.dto.MunicipioDTO;
import sigedan.util.Conexao;

/**
 * Medições diárias de chuva e nível de rio. A tabela deve ter chave única
 * (id_municipio, data_medicao), então uma nova medição do mesmo dia substitui a anterior.
 */
public class DadoClimaticoDAO implements IDAO<DadoClimaticoDTO> {

	private static final String SELECT = "SELECT d.id_dado, d.id_municipio, d.data_medicao, d.precipitacao_mm, "
			+ "d.nivel_rio_m, m.nome AS nome_municipio "
			+ "FROM dado_climatico d JOIN municipio m ON m.id_municipio = d.id_municipio ";

	private static final String INSERT = "INSERT INTO dado_climatico "
			+ "(id_municipio, data_medicao, precipitacao_mm, nivel_rio_m, id_fonte) VALUES (?, ?, ?, ?, ?) "
			+ "ON DUPLICATE KEY UPDATE precipitacao_mm = VALUES(precipitacao_mm), "
			+ "nivel_rio_m = COALESCE(VALUES(nivel_rio_m), nivel_rio_m), id_fonte = VALUES(id_fonte)";

	@Override
	public int inserir(DadoClimaticoDTO d) throws SQLException {
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(INSERT)) {
			preencher(ps, d);
			ps.executeUpdate();
			return d.getId();
		}
	}

	//grava mais medições por vezes(dados usados pela api)
	public int inserirLote(List<DadoClimaticoDTO> dados) throws SQLException {
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(INSERT)) {
			con.setAutoCommit(false);
			for (DadoClimaticoDTO d : dados) {
				preencher(ps, d);
				ps.addBatch();
			}
			ps.executeBatch();
			con.commit();
			return dados.size();
		}
	}

	@Override
	public boolean atualizar(DadoClimaticoDTO d) throws SQLException {
		String sql = "UPDATE dado_climatico SET precipitacao_mm = ?, nivel_rio_m = ? WHERE id_dado = ?";
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			definirDouble(ps, 1, d.getPrecipitacaoMm());
			definirDouble(ps, 2, d.getNivelRioM());
			ps.setInt(3, d.getId());
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public boolean excluir(int id) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement("DELETE FROM dado_climatico WHERE id_dado = ?")) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public DadoClimaticoDTO buscarPorId(int id) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT + "WHERE d.id_dado = ?")) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? montar(rs) : null;
			}
		}
	}

	/** Lista as 100 medições mais recentes. */
	@Override
	public List<DadoClimaticoDTO> listar() throws SQLException {
		return listarPorMunicipio(0, 100);
	}

	/** Lista as medições mais recentes de um município (idMunicipio = 0 significa todos). */
	public List<DadoClimaticoDTO> listarPorMunicipio(int idMunicipio, int limite) throws SQLException {
		List<DadoClimaticoDTO> lista = new ArrayList<DadoClimaticoDTO>();
		String sql = SELECT + (idMunicipio > 0 ? "WHERE d.id_municipio = ? " : "WHERE ? = 0 ")
				+ "ORDER BY d.data_medicao DESC LIMIT ?";
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, idMunicipio);
			ps.setInt(2, limite);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(montar(rs));
				}
			}
		}
		return lista;
	}

	private void preencher(PreparedStatement ps, DadoClimaticoDTO d) throws SQLException {
		ps.setInt(1, d.getMunicipio().getId());
		ps.setDate(2, Date.valueOf(d.getData()));
		definirDouble(ps, 3, d.getPrecipitacaoMm());
		definirDouble(ps, 4, d.getNivelRioM());
		if (d.getFonte() == null) {
			ps.setNull(5, Types.INTEGER);
		} else {
			ps.setInt(5, d.getFonte().getId());
		}
	}

	private DadoClimaticoDTO montar(ResultSet rs) throws SQLException {
		MunicipioDTO m = new MunicipioDTO();
		m.setId(rs.getInt("id_municipio"));
		m.setNome(rs.getString("nome_municipio"));

		DadoClimaticoDTO d = new DadoClimaticoDTO();
		d.setId(rs.getInt("id_dado"));
		d.setMunicipio(m);
		d.setData(rs.getDate("data_medicao").toLocalDate());
		double chuva = rs.getDouble("precipitacao_mm");
		d.setPrecipitacaoMm(rs.wasNull() ? null : chuva);
		double nivel = rs.getDouble("nivel_rio_m");
		d.setNivelRioM(rs.wasNull() ? null : nivel);
		return d;
	}

	private void definirDouble(PreparedStatement ps, int posicao, Double valor) throws SQLException {
		if (valor == null) {
			ps.setNull(posicao, Types.DECIMAL);
		} else {
			ps.setDouble(posicao, valor);
		}
	}

}
