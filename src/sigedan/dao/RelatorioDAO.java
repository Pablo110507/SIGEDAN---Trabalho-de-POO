package sigedan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import sigedan.dto.CategoriaDesastre;
import sigedan.dto.ItemRelatorioDTO;
import sigedan.util.Conexao;

/**
 * Consultas de agrupamento (GROUP BY) usadas nos relatórios e nos gráficos.
 * Cada método devolve uma lista de ItemRelatorioDTO (rótulo + valores).
 */
public class RelatorioDAO {

	private static final String JUNCOES = "FROM ocorrencia o "
			+ "JOIN municipio m ON m.id_municipio = o.id_municipio "
			+ "JOIN estado e ON e.id_estado = m.id_estado "
			+ "JOIN tipo_desastre t ON t.id_tipo = o.id_tipo ";

	/** Municípios da região com mais enchentes (categoria HIDROLOGICO). */
	public List<ItemRelatorioDTO> rankingEnchentes(String regiao, int limite) throws SQLException {
		String sql = "SELECT m.nome AS rotulo, COUNT(*) AS valor, 0 AS valor2 " + JUNCOES
				+ "WHERE t.categoria = 'HIDROLOGICO' AND m.regiao = ? "
				+ "GROUP BY m.id_municipio, m.nome ORDER BY valor DESC, m.nome LIMIT ?";
		return consultar(sql, regiao, limite);
	}

	/** Quantidade de enchentes por ano na região. */
	public List<ItemRelatorioDTO> enchentesPorAno(String regiao) throws SQLException {
		String sql = "SELECT CAST(YEAR(o.data_ocorrencia) AS CHAR) AS rotulo, COUNT(*) AS valor, 0 AS valor2 "
				+ JUNCOES + "WHERE t.categoria = 'HIDROLOGICO' AND m.regiao = ? "
				+ "GROUP BY rotulo ORDER BY rotulo";
		return consultar(sql, regiao, null);
	}

	/** Prejuízo público (valor) e privado (valor2) por município, em R$, nas enchentes da região. */
	public List<ItemRelatorioDTO> prejuizoPorMunicipio(String regiao, int limite) throws SQLException {
		String sql = "SELECT m.nome AS rotulo, SUM(o.prejuizo_publico) AS valor, SUM(o.prejuizo_privado) AS valor2 "
				+ JUNCOES + "WHERE t.categoria = 'HIDROLOGICO' AND m.regiao = ? "
				+ "GROUP BY m.id_municipio, m.nome "
				+ "ORDER BY SUM(o.prejuizo_publico + o.prejuizo_privado) DESC LIMIT ?";
		return consultar(sql, regiao, limite);
	}

	/** Pessoas afetadas (valor) e mortos (valor2) por município, nas enchentes da região. */
	public List<ItemRelatorioDTO> afetadosPorMunicipio(String regiao, int limite) throws SQLException {
		String sql = "SELECT m.nome AS rotulo, SUM(o.feridos + o.desalojados + o.desabrigados) AS valor, "
				+ "SUM(o.mortos) AS valor2 " + JUNCOES
				+ "WHERE t.categoria = 'HIDROLOGICO' AND m.regiao = ? "
				+ "GROUP BY m.id_municipio, m.nome ORDER BY valor DESC LIMIT ?";
		return consultar(sql, regiao, limite);
	}

	/** Enchentes por mês (rótulo AAAA-MM) na região. */
	public List<ItemRelatorioDTO> enchentesPorMes(String regiao) throws SQLException {
		String sql = "SELECT DATE_FORMAT(o.data_ocorrencia, '%Y-%m') AS rotulo, COUNT(*) AS valor, 0 AS valor2 "
				+ JUNCOES + "WHERE t.categoria = 'HIDROLOGICO' AND m.regiao = ? "
				+ "GROUP BY DATE_FORMAT(o.data_ocorrencia, '%Y-%m')";
		return consultar(sql, regiao, null);
	}

	/**
	 * Precipitação mensal média da região (rótulo AAAA-MM): soma a chuva do mês em
	 * cada município e depois tira a média entre os municípios.
	 */
	public List<ItemRelatorioDTO> precipitacaoMensal(String regiao) throws SQLException {
		String sql = "SELECT mes AS rotulo, AVG(total) AS valor, 0 AS valor2 FROM ("
				+ "SELECT DATE_FORMAT(d.data_medicao, '%Y-%m') AS mes, d.id_municipio, "
				+ "SUM(d.precipitacao_mm) AS total "
				+ "FROM dado_climatico d JOIN municipio m ON m.id_municipio = d.id_municipio "
				+ "WHERE m.regiao = ? AND d.precipitacao_mm IS NOT NULL "
				+ "GROUP BY DATE_FORMAT(d.data_medicao, '%Y-%m'), d.id_municipio) x "
				+ "GROUP BY mes ORDER BY mes";
		return consultar(sql, regiao, null);
	}

	/**
	 * Ocorrências por estado (valor) e prejuízo total em R$ (valor2).
	 * Se a categoria for nula, considera todos os tipos de desastre.
	 */
	public List<ItemRelatorioDTO> ocorrenciasPorEstado(CategoriaDesastre categoria) throws SQLException {
		String sql = "SELECT e.sigla AS rotulo, COUNT(*) AS valor, "
				+ "SUM(o.prejuizo_publico + o.prejuizo_privado) AS valor2 " + JUNCOES
				+ "WHERE (? IS NULL OR t.categoria = ?) GROUP BY e.id_estado, e.sigla ORDER BY valor DESC";
		String nome = categoria == null ? null : categoria.name();
		List<ItemRelatorioDTO> lista = new ArrayList<ItemRelatorioDTO>();
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, nome);
			ps.setString(2, nome);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(montar(rs));
				}
			}
		}
		return lista;
	}

	/** Frequência de cada tipo de desastre (todas as regiões). */
	public List<ItemRelatorioDTO> ocorrenciasPorTipo() throws SQLException {
		String sql = "SELECT t.nome AS rotulo, COUNT(*) AS valor, 0 AS valor2 " + JUNCOES
				+ "GROUP BY t.id_tipo, t.nome ORDER BY valor DESC";
		return consultar(sql, null, null);
	}

	// ------------------------------------------------------------------

	/**
	 * Executa a consulta. O primeiro parâmetro (texto) e o segundo (inteiro)
	 * só são usados quando não forem nulos.
	 */
	private List<ItemRelatorioDTO> consultar(String sql, String texto, Integer numero) throws SQLException {
		List<ItemRelatorioDTO> lista = new ArrayList<ItemRelatorioDTO>();
		try (Connection con = Conexao.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			int posicao = 1;
			if (texto != null) {
				ps.setString(posicao++, texto);
			}
			if (numero != null) {
				ps.setInt(posicao, numero);
			}
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					lista.add(montar(rs));
				}
			}
		}
		return lista;
	}

	private ItemRelatorioDTO montar(ResultSet rs) throws SQLException {
		return new ItemRelatorioDTO(rs.getString("rotulo"), rs.getDouble("valor"), rs.getDouble("valor2"));
	}

}
