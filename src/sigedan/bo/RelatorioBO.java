package sigedan.bo;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import sigedan.dao.RelatorioDAO;
import sigedan.dto.CategoriaDesastre;
import sigedan.dto.GraficoDTO;
import sigedan.dto.ItemRelatorioDTO;
import sigedan.util.SigedanException;

/**
 * Prepara os dados dos relatórios: busca os resultados no DAO, faz os cálculos
 * (conversões, correlação, posição no ranking) e devolve um GraficoDTO para ser 
 * aberto no
 * Google Charts.
 */
public class RelatorioBO {

	private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

	private RelatorioDAO dao = new RelatorioDAO();

	/** Quais municípios do Alto Vale registram mais enchentes? */
	public GraficoDTO rankingEnchentes(int limite) throws SigedanException {
		List<ItemRelatorioDTO> itens = buscar("rankingEnchentes", limite);
		GraficoDTO g = novoGrafico("Municípios do Alto Vale com mais enchentes", "BarChart", "Município",
				"Enchentes");
		g.setOpcoes("colors:['#1f6f8b'],legend:{position:'none'},"
				+ "hAxis:{minValue:0,title:'Enchentes registradas (2013-2025)',format:'0',gridlines:{multiple:1}}");
		for (ItemRelatorioDTO item : itens) {
			g.adicionarLinha(item.getRotulo(), (long) item.getValor());
		}
		return g;
	}

	/** Como a frequência das enchentes mudou ao longo dos anos? */
	public GraficoDTO evolucaoAnual() throws SigedanException {
		List<ItemRelatorioDTO> itens = buscar("enchentesPorAno", 0);
		GraficoDTO g = novoGrafico("Evolução anual das enchentes no Alto Vale", "ColumnChart", "Ano", "Enchentes");
		g.setOpcoes("colors:['#1f6f8b'],legend:{position:'none'}");
		ItemRelatorioDTO pior = null;
		for (ItemRelatorioDTO item : itens) {
			g.adicionarLinha(item.getRotulo(), (long) item.getValor());
			if (pior == null || item.getValor() > pior.getValor()) {
				pior = item;
			}
		}
		g.setResumo("Ano com mais enchentes registradas: " + pior.getRotulo() + " (" + (long) pior.getValor()
				+ " ocorrências).");
		return g;
	}

	/** Quais municípios apresentam maiores prejuízos? (R$ milhões, público e privado) */
	public GraficoDTO prejuizos(int limite) throws SigedanException {
		List<ItemRelatorioDTO> itens = buscar("prejuizoPorMunicipio", limite);
		GraficoDTO g = novoGrafico("Municípios com maiores prejuízos nas enchentes (R$ milhões)", "BarChart",
				"Município", "Prejuízo público (R$ milhões)", "Prejuízo privado (R$ milhões)");
		g.setOpcoes("isStacked:true,colors:['#1f6f8b','#e07a1f'],hAxis:{title:'R$ milhões'}");
		double somaPublico = 0;
		double somaPrivado = 0;
		for (ItemRelatorioDTO item : itens) {
			g.adicionarLinha(item.getRotulo(), milhoes(item.getValor()), milhoes(item.getValor2()));
			somaPublico += item.getValor();
			somaPrivado += item.getValor2();
		}
		g.setResumo(String.format(PT_BR, "Soma dos municípios exibidos: R$ %.2f milhões de prejuízo público e "
				+ "R$ %.2f milhões de prejuízo privado.", somaPublico / 1e6, somaPrivado / 1e6));
		return g;
	}

	/** Municípios com mais pessoas afetadas (feridos + desalojados + desabrigados). */
	public GraficoDTO pessoasAfetadas(int limite) throws SigedanException {
		List<ItemRelatorioDTO> itens = buscar("afetadosPorMunicipio", limite);
		GraficoDTO g = novoGrafico("Pessoas afetadas por enchentes (feridos + desalojados + desabrigados)",
				"BarChart", "Município", "Pessoas afetadas", "Mortos");
		g.setOpcoes("colors:['#e07a1f','#c0392b']");
		for (ItemRelatorioDTO item : itens) {
			g.adicionarLinha(item.getRotulo(), (long) item.getValor(), (long) item.getValor2());
		}
		return g;
	}

	/**
	 * Existe associação entre volume de precipitação e quantidade de ocorrências?
	 * Cada ponto é um mês: chuva média mensal da região x enchentes no mês.
	 * Calcula o coeficiente de correlação de Pearson.
	 */
	public GraficoDTO precipitacaoXOcorrencias() throws SigedanException {
		List<ItemRelatorioDTO> chuvas = buscar("precipitacaoMensal", 0);
		List<ItemRelatorioDTO> enchentes;
		try {
			enchentes = dao.enchentesPorMes(MunicipioBO.ALTO_VALE);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao gerar relatório: " + e.getMessage(), e);
		}
		Map<String, Double> enchentesPorMes = new HashMap<String, Double>();
		for (ItemRelatorioDTO item : enchentes) {
			enchentesPorMes.put(item.getRotulo(), item.getValor());
		}

		GraficoDTO g = novoGrafico("Precipitação x enchentes por mês (Alto Vale)", "ScatterChart",
				"Chuva mensal média (mm)", "Enchentes no mês");
		g.setOpcoes("legend:{position:'none'},colors:['#1f6f8b'],pointSize:6,"
				+ "hAxis:{title:'Chuva mensal média (mm)'},vAxis:{title:'Enchentes no mês',minValue:0},"
				+ "trendlines:{0:{color:'#e07a1f',lineWidth:3}}");

		int n = chuvas.size();
		double[] x = new double[n];
		double[] y = new double[n];
		for (int i = 0; i < n; i++) {
			x[i] = chuvas.get(i).getValor();
			y[i] = enchentesPorMes.containsKey(chuvas.get(i).getRotulo())
					? enchentesPorMes.get(chuvas.get(i).getRotulo()) : 0;
			g.adicionarLinha(Math.round(x[i] * 10) / 10.0, (long) y[i]);
		}
		if (n < 3) {
			throw new SigedanException("São necessários pelo menos 3 meses de chuva. "
					+ "Importe os dados climáticos no menu Integrações.");
		}
		double r = correlacao(x, y);
		g.setResumo(String.format(PT_BR, "Correlação de Pearson r = %.2f (%d meses): %s "
				+ "Correlação indica associação, não prova que a chuva causou os eventos.", r, n, interpretar(r)));
		return g;
	}

	/** Como Santa Catarina se compara a outros estados? Se categoria for nula, considera todos os desastres. */
	public GraficoDTO comparacaoEstados(CategoriaDesastre categoria) throws SigedanException {
		List<ItemRelatorioDTO> itens;
		try {
			itens = dao.ocorrenciasPorEstado(categoria);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao gerar relatório: " + e.getMessage(), e);
		}
		if (itens.isEmpty()) {
			throw new SigedanException("Sem dados para este relatório.");
		}
		String nomeCategoria = categoria == null ? "todos os desastres" : categoria.getDescricao().toLowerCase();
		GraficoDTO g = novoGrafico("Ocorrências por estado (" + nomeCategoria + ")", "ColumnChart", "Estado",
				"Ocorrências");
		g.setOpcoes("colors:['#1f6f8b'],legend:{position:'none'},vAxis:{title:'Ocorrências'}");
		int posicao = 0;
		for (int i = 0; i < itens.size(); i++) {
			g.adicionarLinha(itens.get(i).getRotulo(), (long) itens.get(i).getValor());			
			if (itens.get(i).getRotulo().equals("SC")) {
				posicao = i + 1;
			}
		}
		if (posicao > 0) {
			g.setResumo("Santa Catarina ocupa a " + posicao + "ª posição entre os " + itens.size()
					+ " estados com ocorrências registradas.");
		} else {
			g.setResumo("Santa Catarina ainda não tem ocorrências registradas neste filtro.");
		}
		return g;
	}

	/** Frequência de cada tipo de desastre. */
	public GraficoDTO frequenciaPorTipo() throws SigedanException {
		List<ItemRelatorioDTO> itens = buscar("ocorrenciasPorTipo", 0);
		GraficoDTO g = novoGrafico("Frequência por tipo de desastre", "PieChart", "Tipo", "Ocorrências");
		g.setOpcoes("pieSliceText:'percentage',pieHole:0.35,legend:{position:'right'}");
		for (ItemRelatorioDTO item : itens) {
			g.adicionarLinha(item.getRotulo(), (long) item.getValor());
		}
		return g;
	}

	

	/** Executa a consulta pelo nome e garante que há resultados. */
	private List<ItemRelatorioDTO> buscar(String consulta, int limite) throws SigedanException {
		List<ItemRelatorioDTO> itens;
		String regiao = MunicipioBO.ALTO_VALE;
		try {
			switch (consulta) {
			case "rankingEnchentes":
				itens = dao.rankingEnchentes(regiao, limite);
				break;
			case "enchentesPorAno":
				itens = dao.enchentesPorAno(regiao);
				break;
			case "prejuizoPorMunicipio":
				itens = dao.prejuizoPorMunicipio(regiao, limite);
				break;
			case "afetadosPorMunicipio":
				itens = dao.afetadosPorMunicipio(regiao, limite);
				break;
			case "precipitacaoMensal":
				itens = dao.precipitacaoMensal(regiao);
				break;
			default:
				itens = dao.ocorrenciasPorTipo();
				break;
			}
		} catch (SQLException e) {
			throw new SigedanException("Erro ao gerar relatório: " + e.getMessage(), e);
		}
		if (itens.isEmpty()) {
			throw new SigedanException("Sem dados para este relatório. Cadastre ocorrências "
					+ "(e dados climáticos, se for o caso) antes de gerá-lo.");
		}
		return itens;
	}

	private GraficoDTO novoGrafico(String titulo, String tipo, String... colunas) {
		GraficoDTO g = new GraficoDTO();
		g.setTitulo(titulo);
		g.setTipo(tipo);
		for (String coluna : colunas) {
			g.getColunas().add(coluna);
		}
		return g;
	}

	private double milhoes(double valor) {
		return Math.round(valor / 1e6 * 100.0) / 100.0;
	}

	/** Coeficiente de correlação de Pearson entre duas listas de mesmo tamanho. */
	public double correlacao(double[] x, double[] y) {
		int n = x.length;
		double mediaX = 0;
		double mediaY = 0;
		for (int i = 0; i < n; i++) {
			mediaX += x[i];
			mediaY += y[i];
		}
		mediaX /= n;
		mediaY /= n;
		double soma = 0;
		double somaX = 0;
		double somaY = 0;
		for (int i = 0; i < n; i++) {
			soma += (x[i] - mediaX) * (y[i] - mediaY);
			somaX += Math.pow(x[i] - mediaX, 2);
			somaY += Math.pow(y[i] - mediaY, 2);
		}
		if (somaX == 0 || somaY == 0) {
			return 0;
		}
		return soma / Math.sqrt(somaX * somaY);
	}

	private String interpretar(double r) {
		String forca;
		double absoluto = Math.abs(r);
		if (absoluto < 0.3) {
			forca = "fraca";
		} else if (absoluto < 0.7) {
			forca = "moderada";
		} else {
			forca = "forte";
		}
		String sentido = r >= 0 ? "positiva (mais chuva, mais enchentes)" : "negativa";
		return "associação " + forca + " e " + sentido + ".";
	}

}
