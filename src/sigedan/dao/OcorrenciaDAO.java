package sigedan.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import sigedan.dto.CategoriaDesastre;
import sigedan.dto.EnchenteDTO;
import sigedan.dto.EstadoDTO;
import sigedan.dto.FonteDadosDTO;
import sigedan.dto.Gravidade;
import sigedan.dto.MunicipioDTO;
import sigedan.dto.OcorrenciaDTO;
import sigedan.dto.TipoDesastreDTO;
import sigedan.util.Conexao;

public class OcorrenciaDAO implements IDAO<OcorrenciaDTO> {

	private static final String SELECT = "SELECT o.*, "
			+ "m.nome AS m_nome, m.regiao AS m_regiao, m.latitude AS m_lat, m.longitude AS m_lon, "
			+ "e.id_estado AS e_id, e.nome AS e_nome, e.sigla AS e_sigla, "
			+ "t.nome AS t_nome, t.categoria AS t_categoria, "
			+ "f.nome AS f_nome, f.url AS f_url "
			+ "FROM ocorrencia o "
			+ "JOIN municipio m ON m.id_municipio = o.id_municipio "
			+ "JOIN estado e ON e.id_estado = m.id_estado "
			+ "JOIN tipo_desastre t ON t.id_tipo = o.id_tipo "
			+ "LEFT JOIN fonte_dados f ON f.id_fonte = o.id_fonte ";

	@Override
	public int inserir(OcorrenciaDTO o) throws SQLException {
		String sql = "INSERT INTO ocorrencia (id_municipio, id_tipo, id_fonte, data_ocorrencia, gravidade, "
				+ "mortos, feridos, desalojados, desabrigados, prejuizo_publico, prejuizo_privado, "
				+ "observacao, precipitacao_mm, nivel_rio_m) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			preencher(ps, o);
			ps.executeUpdate();
			try (ResultSet rs = ps.getGeneratedKeys()) {
				return rs.next() ? rs.getInt(1) : 0;
			}
		}
	}

	@Override
	public boolean atualizar(OcorrenciaDTO o) throws SQLException {
		String sql = "UPDATE ocorrencia SET id_municipio = ?, id_tipo = ?, id_fonte = ?, data_ocorrencia = ?, "
				+ "gravidade = ?, mortos = ?, feridos = ?, desalojados = ?, desabrigados = ?, "
				+ "prejuizo_publico = ?, prejuizo_privado = ?, observacao = ?, precipitacao_mm = ?, "
				+ "nivel_rio_m = ? WHERE id_ocorrencia = ?";
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			preencher(ps, o);
			ps.setInt(15, o.getId());
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public boolean excluir(int id) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement("DELETE FROM ocorrencia WHERE id_ocorrencia = ?")) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public OcorrenciaDTO buscarPorId(int id) throws SQLException {
		try (Connection con = Conexao.getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT + "WHERE o.id_ocorrencia = ?")) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? montar(rs) : null;
			}
		}
	}

	@Override
	public List<OcorrenciaDTO> listar() throws SQLException {
		return listarUltimas(Integer.MAX_VALUE);
	}

	public List<OcorrenciaDTO> listarUltimas(int limite) throws SQLException {
		List<OcorrenciaDTO> lista = new ArrayList<OcorrenciaDTO>();
		String sql = SELECT + "ORDER BY o.data_ocorrencia DESC, o.id_ocorrencia DESC LIMIT ?";
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, limite);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(montar(rs));
				}
			}
		}
		return lista;
	}

	public List<OcorrenciaDTO> listarPorMunicipio(int idMunicipio) throws SQLException {
		List<OcorrenciaDTO> lista = new ArrayList<OcorrenciaDTO>();
		String sql = SELECT + "WHERE o.id_municipio = ? ORDER BY o.data_ocorrencia DESC";
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, idMunicipio);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(montar(rs));
				}
			}
		}
		return lista;
	}

	/**
	 * Grava várias ocorrências de uma vez (uma conexão, uma transação). Usado nas
	 * importações de arquivo. Retorna quantas foram gravadas.
	 */
	public int inserirLote(List<OcorrenciaDTO> lista) throws SQLException {
		String sql = "INSERT INTO ocorrencia (id_municipio, id_tipo, id_fonte, data_ocorrencia, gravidade, "
				+ "mortos, feridos, desalojados, desabrigados, prejuizo_publico, prejuizo_privado, "
				+ "observacao, precipitacao_mm, nivel_rio_m) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		int total = 0;
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			con.setAutoCommit(false);
			try {
				int pendentes = 0;
				for (OcorrenciaDTO o : lista) {
					preencher(ps, o);
					ps.addBatch();
					pendentes++;
					if (pendentes == 500) {
						total += somar(ps.executeBatch());
						pendentes = 0;
					}
				}
				if (pendentes > 0) {
					total += somar(ps.executeBatch());
				}
				con.commit();
			} catch (SQLException e) {
				con.rollback();
				throw e;
			}
		}
		return total;
	}

	/**
	 * Apaga as ocorrências de uma fonte (opcionalmente só de um estado). Serve para
	 * importar o mesmo arquivo de novo sem duplicar registros.
	 */
	public int excluirPorFonte(int idFonte, String sigla) throws SQLException {
		String sql = "DELETE o FROM ocorrencia o JOIN municipio m ON m.id_municipio = o.id_municipio "
				+ "JOIN estado e ON e.id_estado = m.id_estado WHERE o.id_fonte = ? AND (? IS NULL OR e.sigla = ?)";
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, idFonte);
			ps.setString(2, sigla);
			ps.setString(3, sigla);
			return ps.executeUpdate();
		}
	}

	private int somar(int[] resultados) {
		int soma = 0;
		for (int r : resultados) {
			// o driver pode devolver SUCCESS_NO_INFO (-2) quando não sabe quantas linhas mudaram
			soma += (r == Statement.SUCCESS_NO_INFO) ? 1 : Math.max(r, 0);
		}
		return soma;
	}

	// ------------------------------------------------------------------

	/** Preenche os 14 primeiros parâmetros (iguais no INSERT e no UPDATE). */
	private void preencher(PreparedStatement ps, OcorrenciaDTO o) throws SQLException {
		ps.setInt(1, o.getMunicipio().getId());
		ps.setInt(2, o.getTipo().getId());
		if (o.getFonte() == null) {
			ps.setNull(3, Types.INTEGER);
		} else {
			ps.setInt(3, o.getFonte().getId());
		}
		ps.setDate(4, Date.valueOf(o.getData()));
		ps.setString(5, o.getGravidade().name());
		ps.setInt(6, o.getMortos());
		ps.setInt(7, o.getFeridos());
		ps.setInt(8, o.getDesalojados());
		ps.setInt(9, o.getDesabrigados());
		ps.setDouble(10, o.getPrejuizoPublico());
		ps.setDouble(11, o.getPrejuizoPrivado());
		ps.setString(12, o.getObservacao());

		Double precipitacao = null;
		Double nivelRio = null;
		if (o instanceof EnchenteDTO) {
			EnchenteDTO enchente = (EnchenteDTO) o;
			precipitacao = enchente.getPrecipitacaoMm();
			nivelRio = enchente.getNivelRioM();
		}
		definirDouble(ps, 13, precipitacao);
		definirDouble(ps, 14, nivelRio);
	}

	/** Se o tipo for hidrológico, cria uma EnchenteDTO; senão, uma OcorrenciaDTO comum. */
	private OcorrenciaDTO montar(ResultSet rs) throws SQLException {
		TipoDesastreDTO tipo = new TipoDesastreDTO();
		tipo.setId(rs.getInt("id_tipo"));
		tipo.setNome(rs.getString("t_nome"));
		tipo.setCategoria(CategoriaDesastre.valueOf(rs.getString("t_categoria")));

		OcorrenciaDTO o;
		if (tipo.getCategoria() == CategoriaDesastre.HIDROLOGICO) {
			EnchenteDTO enchente = new EnchenteDTO();
			enchente.setPrecipitacaoMm(lerDouble(rs, "precipitacao_mm"));
			enchente.setNivelRioM(lerDouble(rs, "nivel_rio_m"));
			o = enchente;
		} else {
			o = new OcorrenciaDTO();
		}

		EstadoDTO estado = new EstadoDTO();
		estado.setId(rs.getInt("e_id"));
		estado.setNome(rs.getString("e_nome"));
		estado.setSigla(rs.getString("e_sigla"));

		MunicipioDTO municipio = new MunicipioDTO();
		municipio.setId(rs.getInt("id_municipio"));
		municipio.setNome(rs.getString("m_nome"));
		municipio.setRegiao(rs.getString("m_regiao"));
		municipio.setLatitude(lerDouble(rs, "m_lat"));
		municipio.setLongitude(lerDouble(rs, "m_lon"));
		municipio.setEstado(estado);

		int idFonte = rs.getInt("id_fonte");
		if (!rs.wasNull()) {
			FonteDadosDTO fonte = new FonteDadosDTO();
			fonte.setId(idFonte);
			fonte.setNome(rs.getString("f_nome"));
			fonte.setUrl(rs.getString("f_url"));
			o.setFonte(fonte);
		}

		o.setId(rs.getInt("id_ocorrencia"));
		o.setMunicipio(municipio);
		o.setTipo(tipo);
		o.setData(rs.getDate("data_ocorrencia").toLocalDate());
		o.setGravidade(Gravidade.valueOf(rs.getString("gravidade")));
		o.setMortos(rs.getInt("mortos"));
		o.setFeridos(rs.getInt("feridos"));
		o.setDesalojados(rs.getInt("desalojados"));
		o.setDesabrigados(rs.getInt("desabrigados"));
		o.setPrejuizoPublico(rs.getDouble("prejuizo_publico"));
		o.setPrejuizoPrivado(rs.getDouble("prejuizo_privado"));
		o.setObservacao(rs.getString("observacao"));
		return o;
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

}
