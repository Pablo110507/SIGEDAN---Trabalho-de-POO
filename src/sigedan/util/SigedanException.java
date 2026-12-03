package sigedan.util;

//Exceção própria do sistema (herda de Exception).
//Usada para avisar erros de regra de negócio, de banco ou de API
public class SigedanException extends Exception {

	private static final long serialVersionUID = 1L;

	public SigedanException(String mensagem) {
		super(mensagem);
	}

	public SigedanException(String mensagem, Throwable causa) {
		super(mensagem, causa);
	}

}
