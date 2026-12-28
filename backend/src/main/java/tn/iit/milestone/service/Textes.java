package tn.iit.milestone.service;

final class Textes {

    private Textes() {
    }

    /** Les champs facultatifs laissés vides arrivent en chaîne vide : on stocke null. */
    static String videEnNull(String texte) {
        return texte == null || texte.isBlank() ? null : texte.strip();
    }
}
