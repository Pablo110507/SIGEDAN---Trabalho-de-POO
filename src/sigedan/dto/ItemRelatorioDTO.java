package sigedan.dto;

/**
 * Uma linha de resultado de relatório: um rótulo (município, ano, tipo...)
 * e até dois valores numéricos.
 */
public class ItemRelatorioDTO {

	private String rotulo;
	private double valor;
	private double valor2;

	public ItemRelatorioDTO() {
	}

	public ItemRelatorioDTO(String rotulo, double valor, double valor2) {
		this.rotulo = rotulo;
		this.valor = valor;
		this.valor2 = valor2;
	}

	public String getRotulo() {
		return rotulo;
	}

	public void setRotulo(String rotulo) {
		this.rotulo = rotulo;
	}

	public double getValor() {
		return valor;
	}

	public void setValor(double valor) {
		this.valor = valor;
	}

	public double getValor2() {
		return valor2;
	}

	public void setValor2(double valor2) {
		this.valor2 = valor2;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("ItemRelatorioDTO [rotulo=");
		builder.append(rotulo);
		builder.append(", valor=");
		builder.append(valor);
		builder.append(", valor2=");
		builder.append(valor2);
		builder.append("]");
		return builder.toString();
	}

}
