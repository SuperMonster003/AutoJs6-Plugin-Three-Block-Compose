3-Block Compose permet aux scripts AutoJs6 d'utiliser des interfaces Jetpack Compose et Material 3: le script déclare l'interface via `compose`, et le plugin l'affiche comme page en mode UI, fenêtre flottante ou boîte de dialogue. Le plugin comprend aussi un concepteur visuel et une galerie de composants, ouverts depuis son icône.

### Prise en main

1. Vérifiez que ce plugin est activé dans le Centre des plugins d'AutoJs6.
2. Ouvrez 3-Block Compose depuis son icône et appuyez sur le bouton + "Nouveau projet", ou choisissez "Importer un script ou un zip" dans le menu.
3. Sélectionnez un nœud sur le canevas ou dans "Plan", modifiez-le dans la page "Propriétés", puis appuyez sur "Enregistrer".
4. Dans le menu de la page d'édition, choisissez "Exécuter dans AutoJs6" pour lancer le script, ou "Ouvrir dans l'éditeur AutoJs6" pour continuer à l'écrire.

### Fonctionnalités principales

- **Composants Material 3**: texte, boutons, champs de saisie, listes, navigation, menus, sélecteurs de date, etc., avec état, événements et chaînes de modificateurs.
- **Plusieurs supports**: `compose.mount` affiche une page en mode UI, `compose.floaty` crée une fenêtre flottante, `compose.dialog` affiche une boîte de dialogue et `compose.attach` s'intègre à une mise en page XML.
- **Concepteur visuel**: modifie les projets JavaScript, TSX et "UI (XML)", avec un canevas et les pages "Plan", "Propriétés", "État" et "Console", et affiche les résultats de "Validation" pendant l'édition.
- **Aperçu interactif**: avec "Interagir" activé, un projet JavaScript s'exécute dans un bac à sable restreint du plugin; un projet "UI (XML)" est réellement exécuté par AutoJs6 après une confirmation la première fois.
- **Galerie de composants**: "Galerie de composants" présente l'aperçu et le script des composants par catégorie, avec "Copier le script" et "Exécuter dans AutoJs6".
- **Lien avec l'éditeur**: "Ouvrir dans le concepteur 3-Block Compose" dans le menu de l'éditeur AutoJs6 modifie directement le script courant, et l'éditeur charge les changements au retour après l'enregistrement.
- **Projets**: importez des scripts, des zip et des dossiers, utilisez "Exporter vers un fichier", ou confiez un projet à AutoJs6 avec "Importer dans les scripts AutoJs6".

### Utilisation dans les scripts

Un script en mode UI conserve l'état avec `compose.state` et passe une fonction de rendu à `compose.mount`; l'interface se met à jour quand l'état change:

```js
'ui';

let count = compose.state(0);
compose.mount(function () {
    return compose.Column({padding: 16},
        compose.Text({key: 'count', text: 'Count: ' + count.value}),
        compose.Button({key: 'increment', onClick: function () {
            count.value++;
        }}, 'Increment'));
});
```

- Un script hors mode UI peut créer une fenêtre flottante avec `compose.floaty` une fois l'autorisation de fenêtre flottante accordée à AutoJs6; sans elle, l'appel signale `PERMISSION_REQUIRED` sans ouvrir la page d'autorisation.
- Les fichiers `.tsx` peuvent décrire l'interface avec des balises TSX, ce qui nécessite le plugin TypeScript Engine; les scripts `.js` ordinaires n'en ont pas besoin.
- Dans Bun, utilisez `host.compose` après avoir activé `ui.compose` dans la page de paramètres du plugin Bun Runtime.

### Prérequis

- Android 7.0 ou version ultérieure, AutoJs6 6.8.0 ou version ultérieure.
- Les projets TSX du concepteur nécessitent TypeScript Engine 0.7.0 ou version ultérieure; sans lui, ils s'ouvrent en source en lecture seule.
- Exécuter un projet JavaScript dans l'aperçu interactif nécessite Android 8.0 ou version ultérieure; l'aperçu interactif d'un projet "UI (XML)" nécessite Android 13 ou version ultérieure, et les champs de saisie du canevas ne reçoivent le clavier qu'à partir d'Android 15.
- Le concepteur peut modifier des projets sans AutoJs6; l'exécution, l'ouverture dans l'éditeur AutoJs6 et l'aperçu de mise en page nécessitent qu'AutoJs6 soit installé.

### Questions fréquentes

**Raisons pour lesquelles les appels à `compose` signalent une erreur**

`compose` est fourni par AutoJs6 et rendu par ce plugin. Les appels échouent lorsque ce plugin n'est pas installé, est désactivé ou n'est pas compatible avec AutoJs6; activez ou mettez à jour ce plugin dans le Centre des plugins puis relancez le script, ou vérifiez d'abord avec `compose.isAvailable()`.

**Cas où le montage demande le mode UI**

`compose.mount` ne fonctionne que dans les scripts en mode UI; ajoutez `'ui';` au début du script. Un script hors mode UI peut utiliser `compose.floaty` ou `compose.dialog` à la place.

**Cas où le concepteur exécute des scripts**

Pendant l'édition, le concepteur analyse seulement le script et l'affiche avec le moteur de rendu du plugin; les gestionnaires d'événements ne s'exécutent pas. Avec "Interagir" activé, un projet JavaScript s'exécute dans un bac à sable qui n'offre que compose, console, toast et les minuteurs, et une exécution de plus de 3 secondes environ est arrêtée; un projet "UI (XML)" est exécuté entièrement par AutoJs6, si bien que les effets comme l'accès aux fichiers ou au réseau ont réellement lieu.

**Raisons pour lesquelles le concepteur refuse d'ouvrir certains scripts**

Le concepteur ne reconnaît que les déclarations `compose.state` de premier niveau et un seul appel `compose.mount`, `compose.floaty` ou `compose.dialog`, et conserve les autres instructions telles quelles. Les structures sans équivalent sur le canevas, comme plusieurs montages ou une racine qui n'est pas un composant compose, sont refusées avec la ligne et la colonne.

**Utilisation de ce plugin dans les applications empaquetées**

Une application empaquetée a aussi besoin, à l'exécution, d'un 3-Block Compose compatible installé et activé sur l'appareil, et son état d'activation est enregistré séparément pour cette application.

L'API complète est décrite dans [Documentation AutoJs6 > 3-Block Compose](https://supermonster003.github.io/AutoJs6-Documentation/#/compose), le concepteur dans [Documentation AutoJs6 > Concepteur 3-Block Compose](https://supermonster003.github.io/AutoJs6-Documentation/#/composeDesigner); les autres informations se trouvent sur la [page du projet](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Block-Compose).
