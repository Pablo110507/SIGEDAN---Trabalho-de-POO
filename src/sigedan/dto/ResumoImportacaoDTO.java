package sigedan.dto;

/**
 * Contadores do que aconteceu durante uma importação de arquivo.
 */
public class ResumoImportacaoDTO {

	private int linhasLidas;
	private int gravadas;
	private int tipoIgnorado;
	private int semDataOuCodigo;
	private int municipiosCriados;
	private int mortosSuspeitos;
	private int removidasAntes;

	public int getLinhasLidas() {
		return linhasLidas;
	}

	public void setLinhasLidas(int linhasLidas) {
		this.linhasLidas = linhasLidas;
	}

	public int getGravadas() {
		return gravadas;
	}

	public void setGravadas(int gravadas) {
		this.gravadas = gravadas;
	}

	public int getTipoIgnorado() {
		return tipoIgnorado;
	}

	public void setTipoIgnorado(int tipoIgnorado) {
		this.tipoIgnorado = tipoIgnorado;
	}

	public int getSemDataOuCodigo() {
		return semDataOuCodigo;
	}

	public void setSemDataOuCodigo(int semDataOuCodigo) {
		this.semDataOuCodigo = semDataOuCodigo;
	}

	public int getMunicipiosCriados() {
		return municipiosCriados;
	}

	public void setMunicipiosCriados(int municipiosCriados) {
		this.municipiosCriados = municipiosCriados;
	}

	public int getMortosSuspeitos() {
		return mortosSuspeitos;
	}

	public void setMortosSuspeitos(int mortosSuspeitos) {
		this.mortosSuspeitos = mortosSuspeitos;
	}

	public int getRemovidasAntes() {
		return removidasAntes;
	}

	public void setRemovidasAntes(int removidasAntes) {
		this.removidasAntes = removidasAntes;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Linhas lidas do arquivo: ").append(linhasLidas).append("\n");
		builder.append("Ocorrências gravadas: ").append(gravadas).append("\n");
		builder.append("Ignoradas (tipo de desastre fora do escopo): ").append(tipoIgnorado).append("\n");
		builder.append("Ignoradas (sem data válida ou código IBGE): ").append(semDataOuCodigo).append("\n");
		builder.append("Municípios que não existiam e foram criados: ").append(municipiosCriados).append("\n");
		builder.append("Registros com nº de mortos suspeito (zerado): ").append(mortosSuspeitos).append("\n");
		builder.append("Importação anterior removida antes: ").append(removidasAntes);
		return builder.toString();
	}

}
