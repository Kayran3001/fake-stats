# Fake DonutSMP Stats (Fabric 1.21.11)

Mod client uniquement : panneau de fausses stats, faux classements et paiements fictifs.
Aucune donnee n'est envoyee au serveur. Touche pour ouvrir : `,` (virgule).

## Obtenir le .jar sans rien installer (GitHub)
1. Cree un compte GitHub et un nouveau depot (vide).
2. Envoie tout le contenu de ce dossier dans le depot (bouton "Add file > Upload files", y compris le dossier `.github`).
3. Onglet **Actions** : attends la fin du workflow "Build mod" (environ 2-4 minutes).
4. Clique sur l'execution terminee, section **Artifacts** : telecharge `fake-donutsmp-stats-jar`.
5. Dezippe : le `.jar` va dans `.minecraft/mods` (avec Fabric Loader et Fabric API 1.21.11).

## Compiler chez toi
JDK 21 + Gradle 9.2 : `gradle build` -> `build/libs/fake-donutsmp-stats-1.0.0.jar`.

## Utilisation
Montants : `500M`, `2.5B`, `1T`, `1Q` (K, M, B, T, Q). Virgule ou point = decimale.
Playtime : le champ est en heures. Config : `config/fake_donutsmp_stats.json`.
