package br.com.swgdigital.screenmatch.model;

public enum Category {
    ACAO("Action", "Ação"),
    ROMANCE("Romance", "Romance"),
    CRIME("Crime", "Crime"),
    COMEDIA("Comedy", "Comédia"),
    DRAMA("Drama", "Drama");

    private String categoryOmdb;
    private String categoriaPortugues;

    Category(String categoryOmdb, String categoriaPortugues) {
        this.categoryOmdb = categoryOmdb;
        this.categoriaPortugues = categoriaPortugues;
    }

    public static Category fromString(String text) {
        for (Category c : Category.values()) {
            if (c.categoryOmdb.equalsIgnoreCase(text)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Nenhum categoria encontrada para a string fornecida: " + text);
    }

    public static Category fromPortugues(String text) {
        for (Category c : Category.values()) {
            if (c.categoriaPortugues.equalsIgnoreCase(text)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Nenhum categoria encontrada para a string fornecida: " + text);
    }
}
