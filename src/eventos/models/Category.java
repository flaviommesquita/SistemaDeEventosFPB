package src.eventos.models;

// Enum para representar as categorias de eventos.
// Aqui eu defino vários tipos de categorias que podem ser usados
// para classificar cada evento criado no sistema.
public enum Category {
    MUSICA,
    ESPORTES,
    CULTURA,
    TECNOLOGIA,
    EDUCACAO,
    COMIDA,
    OUTROS;

    // Nessa função eu converto uma string para uma categoria do enum.
    // Isso é útil quando busco valores do banco de dados, que vêm como texto.
    // Também protege contra erros, porque se a string não bater com nenhuma categoria,
    // eu retorno "OUTROS" como opção padrão.
    public static Category fromString(String s) {
        try {
            // Converto o texto para maiúsculas e elimino espaços,
            // para garantir compatibilidade com os nomes do enum.
            return Category.valueOf(s.trim().toUpperCase());
        } catch (Exception e) {
            // Se der erro (exemplo: valor desconhecido),
            // eu classifico a categoria como OUTROS.
            return OUTROS;
        }
    }

    // Essa função retorna uma lista de todas as categorias disponíveis,
    // em formato de texto. Serve para mostrar para o usuário,
    // por exemplo, quando ele precisa escolher uma categoria.
    public static String listAll() {
        StringBuilder sb = new StringBuilder();

        // Percorro todas as categorias declaradas no enum.
        for (Category c : values()) {
            sb.append(c.name()).append(" ");
        }

        // Retorno todas as categorias separadas por espaço.
        return sb.toString().trim();
    }
}
