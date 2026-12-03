package sigedan.dto;

/**
 * Categoria de um tipo de desastre. Enchentes e inundações são HIDROLOGICO.
 */
public enum CategoriaDesastre {

	HIDROLOGICO("Hidrológico"),			//tipo do desastre
	GEOLOGICO("Geológico"),				//tipo do desastre
	METEOROLOGICO("Meteorológico"),		//tipo do desastre	
	CLIMATOLOGICO("Climatológico");		//tipo do desastre

	private String descricao;

	private CategoriaDesastre(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricao() {
		return descricao;
	}

}
