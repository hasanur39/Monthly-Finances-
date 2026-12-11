MY FINANCES - install guide (works from a phone only, no PC)
=============================================================
Your data is stored only on each person's own phone. Nothing is uploaded.

A) EASIEST: install without an APK (free, no ads)
   1. Put the files online (see B-1 below) and open the https link in Chrome on Android.
   2. Chrome menu (three dots) > "Install app" / "Add to Home screen".
   It gets its own icon, opens full screen like an app and works offline.
   iPhone: open in Safari > Share > Add to Home Screen.

B) REAL APK from your phone, free, no ads, no watermark
   1. HOST THE FILES (GitHub Pages, free)
      - Extract this zip with the Files app (Files by Google can open zip files).
      - On github.com (Chrome, turn on "Desktop site" if buttons are small) create an account.
      - New repository named EXACTLY:  yourusername.github.io   (Public)
      - "Add file" > "Upload files" and select ALL files from the extracted folder
        (index.html, manifest.json, sw.js, icon-192.png, icon-512.png).
      - Settings > Pages > Deploy from branch > main > Save. After a minute your app is at
        https://yourusername.github.io
   2. BUILD THE APK (PWABuilder, free and open source, by Microsoft)
      - Open pwabuilder.com in Chrome, paste your https link, Start.
      - Package for stores > Android > Generate package.
      - Choose "Google Play" tab > Signing key: New > Download. You get a zip.
      - Extract it with the Files app. Inside: a signed .apk, an .aab, signing key details and assetlinks.json.
   3. INSTALL
      - Tap the .apk > allow "Install unknown apps" for your Files app/browser when asked > Install.
      - Share the same .apk file with others (WhatsApp, Drive, Telegram).
   4. OPTIONAL: hide the thin browser address bar at the top
      - In GitHub repo use "Add file" > "Create new file", type the name:  .well-known/assetlinks.json
        and paste the contents of assetlinks.json from the PWABuilder zip. Commit.
      - Also keep the empty file .nojekyll in the repo (needed so GitHub serves the .well-known folder).
      - Without this step the app still works, it only shows an address bar.
   KEEP the signing key file from PWABuilder safe. You need the same key to make updates.

NOTES
   * Updating the app later: upload the new index.html to the same repo. Installed apps pick it up
     the next time they open with internet.
   * Back up regularly: open the app > Overview > Your data > Backup. Clearing app/browser data erases it.
   * The salary-sheet photo scan only works inside Claude, so it is hidden in this version.
   * I could not test the APK steps on a phone myself. If a step looks different on screen, send me a screenshot.
