# Portfolio d'Oumaima Jazi

Site vitrine statique et indépendant de l'API AutoLoc. Il ne nécessite ni installation de dépendances ni serveur applicatif.

## Prévisualiser

Ouvre `index.html` dans un navigateur. Les polices personnalisées sont chargées depuis Google Fonts ; des polices système sont utilisées en remplacement si elles ne sont pas disponibles.

## Publier avec GitHub Pages

Le workflow du dépôt publie uniquement le dossier `portfolio/` sur GitHub Pages après chaque modification de ce dossier poussée sur la branche `main`.

1. Dans GitHub, ouvre **Settings > Pages** pour le dépôt.
2. Sous **Build and deployment**, choisis **GitHub Actions** comme source.
3. Envoie les changements sur `main`. Le workflow **Deploy portfolio** publiera le site; son URL apparaîtra dans **Settings > Pages** une fois le déploiement terminé.

## À vérifier et personnaliser avant publication

- Vérifier l'intitulé de poste et la biographie pour qu'ils correspondent au parcours actuel.
- Vérifier les descriptions, les technologies et les périodes des stages et projets.
- Vérifier l'adresse e-mail affichée dans la section Contact et ajouter tes liens LinkedIn/GitHub si tu souhaites les rendre publics.
- Ajouter des liens vers les projets, démos et dépôts disponibles.
- Ne pas publier de coordonnées personnelles ou d'informations du CV sans le vouloir.
- Remplacer ou supprimer toute information qui ne correspond pas au parcours réel.

Le menu mobile, la bascule entre les thèmes sombre et clair, la navigation par ancres et l'année du pied de page sont gérés par `script.js`. Les styles adaptatifs, les deux palettes et les préférences de réduction des animations sont définis dans `styles.css`.
