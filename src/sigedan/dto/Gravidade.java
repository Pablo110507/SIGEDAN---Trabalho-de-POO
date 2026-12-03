package sigedan.dto;

/**
 * Gravidade de uma ocorrência. É calculada pela classe OcorrenciaBO
 * a partir dos impactos registrados.
 */
public enum Gravidade {

	BAIXA("Baixa"),
	MEDIA("Média"),
	ALTA("Alta"),
	CRITICA("Crítica");

	private String descricao;

	private Gravidade(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}

}
