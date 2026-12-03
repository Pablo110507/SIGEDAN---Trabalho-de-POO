package sigedan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import sigedan.dto.EstadoDTO;
import sigedan.dto.MunicipioDTO;
import sigedan.util.Conexao;

public class MunicipioDAO implements IDAO<MunicipioDTO> {

	private static final String SELECT = "SELECT m.id_municipio, m.nome, m.regiao, m.latitude, m.longitude, "
			+ "e.id_estado, e.nome AS nome_estado, e.sigla "
			+ "FROM municipio m JOIN estado e ON e.id_estado = m.id_estado ";

	/**
	 * O id do município é o código do IBGE, por isso é informado e não gerado.
	 * Se já existir, atualiza nome e estado e só troca a região se uma nova for informada.
	 */
	@Override
	public int inserir(MunicipioDTO m) throws SQLException {
		String sql = "INSERT INTO municipio (id_municipio, nome, id_estado, regiao, latitude, longitude) "
				+ "VALUES (?, ?, ?, ?, ?, ?) "
				+ "ON DUPLICATE KEY UPDATE nome = VALUES(nome), id_estado = VALUES(id_estado), "
				+ "regiao = COALESCE(VALUES(regiao), regiao)";
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, m.getId());
			ps.setString(2, m.getNome());
			ps.setInt(3, m.getEstado().getId());
			ps.setString(4, m.getRegiao());
			definirDouble(ps, 5, m.getLatitude());
			definirDouble(ps, 6, m.getLongitude());
			ps.executeUpdate();
			return m.getId();
		}
	}

	@Override
	public boolean atualizar(MunicipioDTO m) throws SQLException {
		String sql = "UPDATE municipio SET nome = ?, id_estado = ?, regiao = ?, latitude = ?, longitude = ? "
				+ "WHERE id_municipio = ?";
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, m.getNome());
			ps.setInt(2, m.getEstado().getId());
			ps.setString(3, m.getRegiao());
			definirDouble(ps, 4, m.getLatitude());
			definirDouble(ps, 5, m.getLongitude());
			ps.setInt(6, m.getId());
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public boolean excluir(int id) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement("DELETE FROM municipio WHERE id_municipio = ?")) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public MunicipioDTO buscarPorId(int id) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT + "WHERE m.id_municipio = ?")) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? montar(rs) : null;
			}
		}
	}

	@Override
	public List<MunicipioDTO> listar() throws SQLException {
		return consultar(SELECT + "ORDER BY m.nome", null);
	}

	public List<MunicipioDTO> listarPorEstado(String sigla) throws SQLException {
		return consultar(SELECT + "WHERE e.sigla = ? ORDER BY m.nome", sigla.toUpperCase());
	}

	public List<MunicipioDTO> listarPorRegiao(String regiao) throws SQLException {
		return consultar(SELECT + "WHERE m.regiao = ? ORDER BY m.nome", regiao);
	}

	/** Busca municípios cujo nome contém o texto informado (máximo 15 resultados). */
	public List<MunicipioDTO> buscarPorNome(String texto) throws SQLException {
		return consultar(SELECT + "WHERE m.nome LIKE ? ORDER BY m.nome LIMIT 15", "%" + texto + "%");
	}

	private List<MunicipioDTO> consultar(String sql, String parametro) throws SQLException {
		List<MunicipioDTO> lista = new ArrayList<MunicipioDTO>();
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			if (parametro != null) {
				ps.setString(1, parametro);
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(montar(rs));
				}
			}
		}
		return lista;
	}

	private MunicipioDTO montar(ResultSet rs) throws SQLException {
		EstadoDTO estado = new EstadoDTO();
		estado.setId(rs.getInt("id_estado"));
		estado.setNome(rs.getString("nome_estado"));
		estado.setSigla(rs.getString("sigla"));

		MunicipioDTO m = new MunicipioDTO();
		m.setId(rs.getInt("id_municipio"));
		m.setNome(rs.getString("nome"));
		m.setRegiao(rs.getString("regiao"));
		m.setLatitude(lerDouble(rs, "latitude"));
		m.setLongitude(lerDouble(rs, "longitude"));
		m.setEstado(estado);
		return m;
	}

	private Double lerDouble(ResultSet rs, String coluna) throws SQLException {
		double valor = rs.getDouble(coluna);
		return rs.wasNull() ? null : valor;
	}

	private void definirDouble(PreparedStatement ps, int posicao, Double valor) throws SQLException {
		if (valor == null) {
			ps.setNull(posicao, Types.DECIMAL);
		} else {
			ps.setDouble(posicao, valor);
		}
	}


	/** Códigos IBGE de todos os municípios cadastrados (para conferir rápido se um município existe). */
	public Set<Integer> listarCodigos() throws SQLException {
		Set<Integer> codigos = new HashSet<Integer>();
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement("SELECT id_municipio FROM municipio");
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				codigos.add(rs.getInt(1));
			}
		}
		return codigos;
	}

}
