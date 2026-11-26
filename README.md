# Playlist API

J’ai créé une API REST en Java 17 avec Spring Boot pour gérer des playlists. Elle permet d’ajouter, de retirer et de déplacer des morceaux, de les mélanger, d’obtenir des recommandations par genre et d’exporter une playlist en JSON, M3U ou PLS. Le lecteur global gère la lecture, la pause, la reprise et l’arrêt.

## Lancer le projet

Il faut Java 17 et Maven. Depuis le dossier qui contient le `pom.xml`, lancez :

```bash
mvn spring-boot:run
```

L’API tourne par défaut sur `http://localhost:8080`. Pour essayer, ouvrez `GET /songs` ou `GET /playlists` dans Postman. H2 permet de lancer le projet sans installer de serveur de base de données.

Pour lancer les tests JUnit, utilisez `mvn test`.

## Organisation du code

J’ai séparé les contrôleurs, qui reçoivent les requêtes, des services, qui appliquent les règles métier. Les repositories Spring Data JPA gèrent l’accès à la base.

J’ai utilisé le pattern **Strategy** pour pouvoir changer l’algorithme de mélange ou le format d’export selon la requête. Le lecteur utilise un **service singleton Spring** pour partager le même état entre les requêtes.

## Améliorations possibles

L’état du lecteur est conservé en mémoire et disparaît au redémarrage. Je pourrais le stocker en base et améliorer les recommandations en tenant compte des artistes déjà présents dans la playlist.
