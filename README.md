# BiblioJDBCL3

Projet Java du module Java avancé - L3 Génie Logiciel, ISI.

Application console pour gérer les livres et les emprunts d'une bibliothèque.
Tout l'accès aux données se fait en JDBC, sans ORM.

## Ce qu'il faut

- JDK 21
- Maven
- Docker (pour la base)

## Lancer la base

```bash
docker compose up -d
```

Le conteneur tourne sur le port 5433 et pas 5432, parce que j'ai déjà un
PostgreSQL installé sur ma machine qui occupe le 5432.

Ensuite il faut créer les tables et mettre les données :

```bash
docker compose exec -T db psql -U biblio -d biblio_l3 -f /sql/schema-postgres.sql
docker compose exec -T db psql -U biblio -d biblio_l3 -f /sql/data.sql
```

Attention : si on relance data.sql alors que les données sont déjà là, ça crée
des doublons dans author et loan (ces tables n'ont pas de contrainte UNIQUE).
Pour repartir de zéro :

```bash
docker compose exec -T db psql -U biblio -d biblio_l3 -c "TRUNCATE loan, book, student, author, category RESTART IDENTITY CASCADE;"
docker compose exec -T db psql -U biblio -d biblio_l3 -f /sql/data.sql
```

## Configurer la connexion

Les identifiants ne sont pas dans le code, ils sont dans un fichier à part.
Il faut copier l'exemple :

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

Par défaut :

```
db.url=jdbc:postgresql://localhost:5433/biblio_l3
db.user=biblio
db.password=biblio
```

db.properties est dans le .gitignore, seul db.properties.example est sur Git.

## Compiler et lancer

```bash
mvn clean package
java -jar target/biblio-jdbc-l3-1.0.0.jar
```

Pour les tests (la base doit tourner) :

```bash
mvn test
```

## Organisation du code

```
sn.isi.biblio
├── model       les classes Book, Author, Category, Student, Loan
├── dao         les requêtes SQL, une interface + une impl par table
├── service     les règles métier et les transactions
├── ui          le menu console
├── config      DatabaseConnection, qui lit db.properties
└── exception   DaoException et BusinessRuleException
```

L'idée c'est que chaque couche n'appelle que celle du dessous :
ui appelle service, service appelle dao, et il n'y a du SQL que dans les dao.

## Le menu

6 modules : catégories, auteurs, livres, étudiants, emprunts, statistiques.

## Les règles pour emprunter

Un emprunt est refusé si :
- il n'y a plus d'exemplaire disponible
- l'étudiant a déjà 3 emprunts en cours
- l'étudiant a un emprunt en retard

Un emprunt est en cours quand return_date est NULL, et en retard quand en plus
due_date est passée.

L'emprunt écrit dans loan et modifie available_copies dans book. Comme ça touche
deux tables, c'est fait dans une transaction : setAutoCommit(false), puis commit
si tout va bien ou rollback s'il y a une erreur. Le point important c'est que la
même Connection est passée aux deux DAO, sinon ça ferait deux transactions
séparées et le rollback ne rattraperait que la moitié.

Au retour on compte 100 FCFA par jour de retard.

## Les données de test

5 catégories, 10 auteurs, 30 livres, 15 étudiants et 20 emprunts, dont 4 en
retard pour pouvoir tester la règle.

## Les tests

Deux tests dans LoanServiceTest :
- un emprunt refusé ne doit rien laisser derrière lui (pas de ligne dans loan,
  pas de décrément du stock) : c'est le test du rollback
- un emprunt accepté décrémente le stock et le retour le remet

## Pas fait

- la pagination avec LIMIT/OFFSET
- le script pour MySQL

Les deux sont marqués facultatifs dans le sujet.
