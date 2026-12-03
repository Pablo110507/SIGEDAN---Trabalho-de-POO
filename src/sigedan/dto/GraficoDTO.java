package sigedan.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Dados prontos para virar um gráfico do Google Charts: título, tipo do gráfico,
 * nomes das colunas e as linhas de dados.
 */
public class GraficoDTO {

	private String titulo;
	private String tipo; 
	private List<String> colunas = new ArrayList<String>();//é uma lista de textos com o nome de cada coluna do gráfico, por exemplo ["Município", "Enchentes"]. Ela já 
														   //começa vazia, em vez de null, para dar para ir adicionando.
	private List<Object[]> linhas = new ArrayList<Object[]>();
	private String opcoes = ""; // opções extras do Google Charts, em JavaScript
	private String resumo; // texto de análise exibido abaixo do gráfico (pode ser nulo)

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public List<String> getColunas() {
		return colunas;
	}

	public void setColunas(List<String> colunas) {
		this.colunas = colunas;
	}

	public List<Object[]> getLinhas() {
		return linhas;
	}

	public void setLinhas(List<Object[]> linhas) {
		this.linhas = linhas;
	}

	public String getOpcoes() {
		return opcoes;
	}

	public void setOpcoes(String opcoes) {
		this.opcoes = opcoes;
	}

	public String getResumo() {
		return resumo;
	}

	public void setResumo(String resumo) {
		this.resumo = resumo;
	}

	public void adicionarLinha(Object... valores) {
		linhas.add(valores);
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("GraficoDTO [titulo=");
		builder.append(titulo);
		builder.append(", tipo=");
		builder.append(tipo);
		builder.append(", colunas=");
		builder.append(colunas);
		builder.append(", linhas=");
		builder.append(linhas.size());
		builder.append("]");
		return builder.toString();
	}

}
