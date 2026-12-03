package sigedan.bo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import sigedan.dao.DadoClimaticoDAO;
import sigedan.dto.DadoClimaticoDTO;
import sigedan.util.SigedanException;

public class DadoClimaticoBO {

	private DadoClimaticoDAO dao = new DadoClimaticoDAO();

	public void cadastrar(DadoClimaticoDTO d) throws SigedanException {
		if (d.getMunicipio() == null) {
			throw new SigedanException("O município é obrigatório.");
			//Se o município da medição estiver vazio.
			//lança o erro "O município é obrigatório.
		}
		if (d.getData() == null || d.getData().isAfter(LocalDate.now())) {
			throw new SigedanException("Informe uma data válida (não futura).");
			//Se a data estiver vazia, ou se a data for depois de hoje
			// lança o erro "Informe uma data válida (não futura)."
		}
		if (d.getPrecipitacaoMm() == null && d.getNivelRioM() == null) {
			throw new SigedanException("Informe a precipitação ou o nível do rio.");
			//Se a chuva estiver vazia e o nível do rio também estiver vazio.
			// lança o erro "Informe a precipitação ou o nível do rio.
		}
		if (d.getPrecipitacaoMm() != null && (d.getPrecipitacaoMm() < 0 || d.getPrecipitacaoMm() > 1000)) {
			throw new SigedanException("A precipitação diária deve estar entre 0 e 1000 mm.");
			//Se a chuva foi preenchida e ela for menor que 0 ou maior que 1000.
			//lança o erro "A precipitação diária deve estar entre 0 e 1000 mm.
		}
		if (d.getNivelRioM() != null && (d.getNivelRioM() < 0 || d.getNivelRioM() > 30)) {
			throw new SigedanException("O nível do rio deve estar entre 0 e 30 metros.");
			//Se o nível do rio foi preenchido e ele for menor que 0 ou maior que 30.
			//lança o erro "O nível do rio deve estar entre 0 e 30 metros.
		}
		
		
		
		try {
			dao.inserir(d);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao cadastrar dado climático: " + e.getMessage(), e);
		}
	}

	public List<DadoClimaticoDTO> listarPorMunicipio(int idMunicipio, int limite) throws SigedanException {
		try {
			return dao.listarPorMunicipio(idMunicipio, limite);
		} catch (SQLException e) {
			throw new SigedanException("Erro ao listar dados climáticos: " + e.getMessage(), e);
		}
	}

}

//TRATAMENTO DE ERROS:
//throw new -> lança o erro na hora e para o método ali (ex.: throw new SigedanException("msg")).
//throws    -> fica na assinatura do método e avisa: "este método pode lançar esse erro".
//try       -> tenta executar um código que pode dar erro.
//catch     -> se der erro dentro do try, pega o erro e mostra a mensagem, sem fechar o programa.
//No SIGEDAN: o BO valida e lança SigedanException; a view chama o BO dentro do try/catch.
