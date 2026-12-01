SPOTIFYSYNC - setup

PART A: Spotify Developer app (one-time, ~2 minutes)
  1. Go to https://developer.spotify.com/dashboard and log in.
  2. Click "Create app". Any name/description is fine.
  3. Redirect URI: enter EXACTLY  http://127.0.0.1:53134/callback
  4. Save. Open the app, click "Settings", and copy the "Client ID".

PART B: Build the mod (same process as before)
  1. Create a new GitHub repository, e.g. "spotifysync".
  2. Upload everything inside this folder (build.gradle, src, .github, etc.)
     using "Add file > Upload files". If the Actions tab doesn't show a
     "build" workflow afterward, create .github/workflows/build.yml by hand
     with "Add file > Create new file" and paste in the contents of that file.
  3. Open the Actions tab, wait for the green check, download "spotifysync-jar"
     from Artifacts, and use the jar WITHOUT "-sources" in its name.
  4. Modrinth App: Fabric 1.21.11 instance + Fabric API + this jar in mods.

PART C: First-time login (in Minecraft, in a world)
  1. Type:  /spotifysync setclientid YOUR_CLIENT_ID
  2. Type:  /spotifysync login
     Your browser opens -- log in and approve. Return to Minecraft once it
     says "Spotify connected."
  3. Play a song on any Spotify device. Lyrics appear floating above your head
     within a few seconds once a synced lyric file is found.

CONTROLS
  Right Arrow = next song      Left Arrow = previous song
  Up Arrow    = replay song    Down Arrow = show/hide the lyrics

CUSTOMIZING
  /spotifysync color black   (or white / cyan)
  /spotifysync font alt      (Minecraft's stylised font)
  /spotifysync font default  (normal font)

NOTES
  - Needs Spotify Premium for skip/previous/replay (Spotify restricts those
    to Premium accounts for every app, not just this one).
  - Lyrics come from lrclib.net, a free community lyrics database. Not every
    song has synced lyrics there; if none are found, nothing is shown.
  - Nothing here reads your Spotify password -- login happens in your normal
    browser, the same way "Log in with Spotify" works on any website.
