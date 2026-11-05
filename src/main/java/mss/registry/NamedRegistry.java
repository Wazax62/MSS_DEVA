package mss.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

import mss.exception.DuplicateNameException;

/**
 * Registre de session d'éléments nommés : les éléments prédéfinis, puis ceux créés par le
 * testeur. Un nom ne peut y figurer qu'une fois, sans tenir compte des majuscules ni des espaces
 * autour (SEL 4.1 et 4.3.5). Le registre vit en mémoire : il disparaît à la fermeture de STPSIV
 * (SEL 4.14).
 *
 * @param <T> type des éléments
 */
public final class NamedRegistry<T> {

    private final String kind;
    private final Function<T, String> nameOf;
    private final List<T> items = new ArrayList<>();

    /**
     * Crée le registre avec ses éléments prédéfinis.
     *
     * @param kind       début du message de refus, par exemple « Une mémoire nommée »
     * @param nameOf     extraction du nom d'un élément, non nulle
     * @param predefined éléments disponibles dès le lancement, noms uniques
     */
    public NamedRegistry(String kind, Function<T, String> nameOf, List<T> predefined) {
        this.kind = Objects.requireNonNull(kind, "kind");
        this.nameOf = Objects.requireNonNull(nameOf, "nameOf");
        for (T item : Objects.requireNonNull(predefined, "predefined")) {
            if (contains(nameOf.apply(item))) {
                throw new IllegalArgumentException("Nom prédéfini en double : "
                        + nameOf.apply(item));
            }
            items.add(item);
        }
    }

    /**
     * Indique si un nom est déjà utilisé.
     *
     * @param name nom à vérifier, non nul
     * @return vrai si un élément porte déjà ce nom
     */
    public boolean contains(String name) {
        String key = normalize(name);
        return items.stream().anyMatch(item -> normalize(nameOf.apply(item)).equals(key));
    }

    /**
     * Construit le message de refus pour un nom déjà utilisé.
     *
     * @param name nom refusé, non nul
     * @return par exemple « Une mémoire nommée "Mémoire1" existe déjà. »
     */
    public String duplicateMessage(String name) {
        return kind + " \"" + name.trim() + "\" existe déjà.";
    }

    /**
     * Ajoute un élément créé pendant la session.
     *
     * @param item élément, non nul
     * @throws DuplicateNameException si son nom est déjà utilisé
     */
    public void register(T item) throws DuplicateNameException {
        Objects.requireNonNull(item, "item");
        String name = nameOf.apply(item);
        if (contains(name)) {
            throw new DuplicateNameException(duplicateMessage(name));
        }
        items.add(item);
    }

    /**
     * Retourne tous les éléments : prédéfinis d'abord, puis dans l'ordre de création.
     *
     * @return une vue non modifiable
     */
    public List<T> all() {
        return Collections.unmodifiableList(items);
    }

    private static String normalize(String name) {
        return Objects.requireNonNull(name, "name").trim().toLowerCase(Locale.ROOT);
    }
}
