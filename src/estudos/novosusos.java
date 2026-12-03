package estudos;

public @interface novosusos {
	
	
	//Pattern: é tipo um "filtro de busca". Descreve o formato do que quer achar num texto.
	//Matcher: é quem passa o filtro no texto procurando. find() = "achou mais um?"
	//  e group(1) = "me dá a parte que eu marquei com parênteses".

	//throws: é um aviso na porta do método: "cuidado, aqui pode dar erro".
	//  Se der ruim, o problema sobe pra quem chamou o método resolver.
	//try: "tenta fazer essa parte, caso a outra dê erro(aprendemos aula passada)".
	//catch: "se deu ruim no try, faz isso em vez de travar tudo" (tipo mostrar uma mensagem).
	//getMessage(): pega o texto explicando o que deu errado.

	//List: uma lista, tipo lista de compras. Vai colocando coisas e ela cresce sozinha.
	//List<algo>: o que tá dentro do <> diz o que vai na lista.
	//  List<String> = lista de palavras | List<OcorrenciaDTO> = lista de ocorrências.

	//colors, legend, position (RelatorioBO): são só configurações de aparência do gráfico.
	//  colors = cor das barras | legend none = esconde aquela caixinha de legenda.
	//  O Java só escreve isso no arquivo HTML, quem lê e desenha é o Google Charts.

	//FROM: no SQL, é "de qual tabela" você quer pegar os dados.
	//JOIN: junta duas tabelas que têm ligação.
	//  Ex.: a ocorrência só sabe o número do município; o JOIN vai lá e pega o nome da cidade.
}
