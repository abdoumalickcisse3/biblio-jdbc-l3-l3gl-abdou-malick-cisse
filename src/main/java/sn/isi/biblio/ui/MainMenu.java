package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.*;
import sn.isi.biblio.service.*;

import java.util.List;

public class MainMenu {

    private final CategoryService categories = new CategoryService();
    private final AuthorService   authors    = new AuthorService();
    private final BookService     books      = new BookService();
    private final StudentService  students   = new StudentService();
    private final LoanService     loans      = new LoanService();
    private final StatsService    stats      = new StatsService();

    public void run() {
        boolean quit = false;
        while (!quit) {
            Console.title("BiblioJDBCL3 - menu principal");
            Console.info("""
                    1. Categories
                    2. Auteurs
                    3. Livres
                    4. Etudiants
                    5. Emprunts
                    6. Statistiques
                    0. Quitter""");

            try {
                switch (Console.ask("Choix")) {
                    case "1" -> categoryMenu();
                    case "2" -> authorMenu();
                    case "3" -> bookMenu();
                    case "4" -> studentMenu();
                    case "5" -> loanMenu();
                    case "6" -> statsMenu();
                    case "0" -> quit = true;
                    default  -> Console.error("Choix invalide.");
                }
            } catch (BusinessRuleException | DaoException ex) {
                Console.error(ex.getMessage());
                Console.pause();
            }
        }
        Console.info("\nAu revoir.");
    }

    private void categoryMenu() {
        Console.title("Categories");
        Console.info("1. Lister  2. Ajouter  3. Renommer  4. Supprimer  0. Retour");
        switch (Console.ask("Choix")) {
            case "1" -> { categories.listWithBookCount().forEach(c -> Console.info("  " + c)); Console.pause(); }
            case "2" -> { Console.info("  Creee : " + categories.create(Console.ask("Libelle"))); Console.pause(); }
            case "3" -> { categories.rename(Console.askInt("Id"), Console.ask("Nouveau libelle"));
                          Console.info("  Modifiee."); Console.pause(); }
            case "4" -> { categories.delete(Console.askInt("Id")); Console.info("  Supprimee."); Console.pause(); }
            default  -> { }
        }
    }

    private void authorMenu() {
        Console.title("Auteurs");
        Console.info("1. Lister  2. Ajouter  3. Modifier  4. Supprimer  5. Rechercher  6. Ses livres  0. Retour");
        switch (Console.ask("Choix")) {
            case "1" -> { authors.listAll().forEach(a -> Console.info("  " + a)); Console.pause(); }
            case "2" -> { Console.info("  Cree : " + authors.create(
                            Console.ask("Nom"), Console.askOptional("Prenom"),
                            Console.askOptional("Nationalite"))); Console.pause(); }
            case "3" -> { authors.update(Console.askInt("Id"), Console.ask("Nom"),
                            Console.askOptional("Prenom"), Console.askOptional("Nationalite"));
                          Console.info("  Modifie."); Console.pause(); }
            case "4" -> { authors.delete(Console.askInt("Id")); Console.info("  Supprime."); Console.pause(); }
            case "5" -> { show(authors.searchByName(Console.ask("Nom recherche"))); Console.pause(); }
            case "6" -> { show(authors.booksOf(Console.askInt("Id de l auteur"))); Console.pause(); }
            default  -> { }
        }
    }

    private void bookMenu() {
        Console.title("Livres");
        Console.info("1. Lister  2. Ajouter  3. Supprimer  4. Rechercher  5. Detail  0. Retour");
        switch (Console.ask("Choix")) {
            case "1" -> { show(books.listAll()); Console.pause(); }
            case "2" -> {
                Book b = books.create(
                        Console.ask("ISBN"), Console.ask("Titre"),
                        Console.askIntOptional("Annee"), Console.askOptional("Editeur"),
                        Console.askIntOptional("Nombre de pages"),
                        Console.askInt("Nombre d exemplaires"),
                        Console.askInt("Id de la categorie"), Console.askInt("Id de l auteur"));
                Console.info("  Cree : " + b);
                Console.pause();
            }
            case "3" -> { books.delete(Console.askInt("Id")); Console.info("  Supprime."); Console.pause(); }
            case "4" -> { show(books.search(Console.ask("Mot cle (titre, ISBN, auteur, categorie)")));
                          Console.pause(); }
            case "5" -> {
                Book b = books.detail(Console.askInt("Id"));
                Console.info("  Titre     : " + b.getTitle());
                Console.info("  ISBN      : " + b.getIsbn());
                Console.info("  Auteur    : " + b.getAuthorName());
                Console.info("  Categorie : " + b.getCategoryLabel());
                Console.info("  Editeur   : " + b.getPublisher() + "  (" + b.getPublicationYear() + ")");
                Console.info("  Pages     : " + b.getPageCount());
                Console.info("  Stock     : " + b.getAvailableCopies() + " / " + b.getTotalCopies());
                Console.pause();
            }
            default -> { }
        }
    }

    private void studentMenu() {
        Console.title("Etudiants");
        Console.info("1. Lister  2. Ajouter  3. Supprimer  4. Par matricule  5. Par nom  6. Historique  0. Retour");
        switch (Console.ask("Choix")) {
            case "1" -> { students.listAll().forEach(s -> Console.info("  " + s)); Console.pause(); }
            case "2" -> { Console.info("  Cree : " + students.create(
                            Console.ask("Matricule"), Console.ask("Nom"), Console.ask("Prenom"),
                            Console.ask("Email"), Console.askOptional("Filiere"),
                            Console.askOptional("Niveau (L1..M2)"))); Console.pause(); }
            case "3" -> { students.delete(Console.askInt("Id")); Console.info("  Supprime."); Console.pause(); }
            case "4" -> { Console.info("  " + students.byNumber(Console.ask("Matricule"))); Console.pause(); }
            case "5" -> { students.searchByName(Console.ask("Nom")).forEach(s -> Console.info("  " + s));
                          Console.pause(); }
            case "6" -> { show(students.history(Console.askInt("Id de l etudiant"))); Console.pause(); }
            default  -> { }
        }
    }

    private void loanMenu() {
        Console.title("Emprunts");
        Console.info("1. Emprunter  2. Retourner  3. En cours  4. En retard  0. Retour");
        switch (Console.ask("Choix")) {
            case "1" -> {
                Loan l = loans.borrowBook(Console.askInt("Id de l etudiant"), Console.askInt("Id du livre"));
                Console.info("  Emprunt enregistre, retour prevu le " + l.getDueDate());
                Console.pause();
            }
            case "2" -> {
                int penalty = loans.returnBook(Console.askInt("Id de l emprunt"));
                Console.info(penalty > 0
                        ? "  Retour enregistre. Penalite : " + penalty + " FCFA"
                        : "  Retour enregistre, dans les delais.");
                Console.pause();
            }
            case "3" -> { show(loans.listActive()); Console.pause(); }
            case "4" -> {
                List<Loan> late = loans.listOverdue();
                if (late.isEmpty()) Console.info("  Aucun retard.");
                else late.forEach(l -> Console.info("  " + l));
                Console.pause();
            }
            default -> { }
        }
    }

    private void statsMenu() {
        Console.title("Statistiques");
        Console.info("Les 5 livres les plus empruntes :");
        stats.topBooks().forEach(Console::info);
        Console.info("\nEmprunts par categorie :");
        stats.byCategory().forEach(Console::info);
        Console.info("\nLes 5 etudiants les plus actifs :");
        stats.topStudents().forEach(Console::info);
        Console.info("\nTaux d occupation du fonds :");
        Console.info(stats.occupancy());
        Console.pause();
    }

    private void show(List<?> items) {
        if (items.isEmpty()) {
            Console.info("  Aucun resultat.");
            return;
        }
        items.forEach(i -> Console.info("  " + i));
        Console.info("  (" + items.size() + " resultat(s))");
    }
}
