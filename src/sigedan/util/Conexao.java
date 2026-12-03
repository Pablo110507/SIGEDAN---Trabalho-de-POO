package sigedan.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

//Abre a conexão do Java com o banco MySQL usando JDBC.
//Todos os DAOs chamam getConnection() quando precisam falar com o banco.
//serve como uma API pra conectar o banco com o eclipse



public class Conexao {

	private static final String URL = "jdbc:mysql://localhost:3306/sigedan"
			+ "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo";
	private static final String USUARIO = "pablo";
	private static final String SENHA = "110507";

	public static Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL, USUARIO, SENHA);
	}

}
