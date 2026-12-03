package sigedan.dto;

import java.time.LocalDate;

/**
 * Registro de um desastre em um município. Guarda os impactos sociais
 * (vítimas) e econômicos (prejuízos públicos e privados).
 */
public class OcorrenciaDTO {

	private int id;
	private MunicipioDTO municipio;
	private TipoDesastreDTO tipo;
	private FonteDadosDTO fonte; // pode ser nula
	private LocalDate data;
	private Gravidade gravidade;
	private int mortos;
	private int feridos;
	private int desalojados;
	private int desabrigados;
	private double prejuizoPublico;
	private double prejuizoPrivado;
	private String observacao;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public MunicipioDTO getMunicipio() {
		return municipio;
	}

	public void setMunicipio(MunicipioDTO municipio) {
		this.municipio = municipio;
	}

	public TipoDesastreDTO getTipo() {
		return tipo;
	}

	public void setTipo(TipoDesastreDTO tipo) {
		this.tipo = tipo;
	}

	public FonteDadosDTO getFonte() {
		return fonte;
	}

	public void setFonte(FonteDadosDTO fonte) {
		this.fonte = fonte;
	}

	public LocalDate getData() {
		return data;
	}

	public void setData(LocalDate data) {
		this.data = data;
	}

	public Gravidade getGravidade() {
		return gravidade;
	}

	public void setGravidade(Gravidade gravidade) {
		this.gravidade = gravidade;
	}

	public int getMortos() {
		return mortos;
	}

	public void setMortos(int mortos) {
		this.mortos = mortos;
	}

	public int getFeridos() {
		return feridos;
	}

	public void setFeridos(int feridos) {
		this.feridos = feridos;
	}

	public int getDesalojados() {
		return desalojados;
	}

	public void setDesalojados(int desalojados) {
		this.desalojados = desalojados;
	}

	public int getDesabrigados() {
		return desabrigados;
	}

	public void setDesabrigados(int desabrigados) {
		this.desabrigados = desabrigados;
	}

	public double getPrejuizoPublico() {
		return prejuizoPublico;
	}

	public void setPrejuizoPublico(double prejuizoPublico) {
		this.prejuizoPublico = prejuizoPublico;
	}

	public double getPrejuizoPrivado() {
		return prejuizoPrivado;
	}

	public void setPrejuizoPrivado(double prejuizoPrivado) {
		this.prejuizoPrivado = prejuizoPrivado;
	}

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
	}

	// Pessoas afetadas = feridos + desalojados + desabrigados. 
	public int getTotalAfetados() {
		return feridos + desalojados + desabrigados;
	}

	public double getPrejuizoTotal() {
		return prejuizoPublico + prejuizoPrivado;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("OcorrenciaDTO [id=");
		builder.append(id);
		builder.append(", municipio=");
		builder.append(municipio == null ? null : municipio.getNome());
		builder.append(", tipo=");
		builder.append(tipo == null ? null : tipo.getNome());
		builder.append(", data=");
		builder.append(data);
		builder.append(", gravidade=");
		builder.append(gravidade);
		builder.append(", mortos=");
		builder.append(mortos);
		builder.append(", feridos=");
		builder.append(feridos);
		builder.append(", desalojados=");
		builder.append(desalojados);
		builder.append(", desabrigados=");
		builder.append(desabrigados);
		builder.append(", prejuizoPublico=");
		builder.append(prejuizoPublico);
		builder.append(", prejuizoPrivado=");
		builder.append(prejuizoPrivado);
		builder.append("]");
		return builder.toString();
	}

}
