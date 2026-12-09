# Fuji Remote

An open-source Android companion for Fujifilm cameras. It's built for the **X100VI** (firmware
1.30 and later, with Fujifilm's "secure" Bluetooth pairing). Everyday use is **Bluetooth LE**, and it
covers what Fujifilm's XApp does over Bluetooth, without the clutter. Loading recipes into the
camera's custom slots uses a **USB-C cable**, the only way the camera accepts them one slot at a time.
**Photos** and **remote shooting** use the camera's own **Wi-Fi**, started from Bluetooth as XApp does.

- **Camera**: live status of everything the camera reports, a remote shutter release, and
  **Photos** (browse the card, import) and **Remote** (live view, exposure, shutter) over Wi-Fi
- **Recipes**: the C1–C7 custom settings on the camera; a library of 30 recipes after film stocks
  and films; a **Lab** to try settings on a picture; and loading any recipe into a slot (over USB,
  after a backup)
- **Equipment**: shutter count and every usage counter the camera keeps
- **Backups**: back up the camera's settings (your **C1–C7 recipes** included), restore them, and
  import backup files saved elsewhere
- **Settings**: clock sync, optional location sync (geotagging), the camera's Bluetooth settings,
  and the **log**

No account, no ads, no cloud. **No camera firmware is decompiled, modified, flashed,
or redistributed.**

---

## The app

| Tab | What's on it |
|---|---|
| **Camera** | Before connecting: find and pair a camera, or reconnect to a paired one. Connected, laid out like Hasselblad's app: a card with the camera's name set wide and a row of spec icons (shots, power, Wi-Fi, firmware), then the **Photos** and **Remote** tiles (Wi-Fi, see below), a readout strip (shots, power, Wi-Fi, firmware), the **remote release** (hold to focus, let go to shoot), and every value the camera reports, decoded and kept live. **State:** power switch, Wi-Fi access point, pictures waiting, why it's busy, card, firmware update. **Camera:** model, name, serial, firmware, model code. **Connection:** paired phones, connect while off, location sync and interval, transfer settings, activity log. **Lens**, and **Technical** details. |
| **Recipes** | Three sections. **Camera**: the C1–C7 names, read over Bluetooth from the camera's settings file when you open it (about 2 seconds; offline, the newest backup stands in), and, over USB, every setting of every slot. **Library**: 30 recipes after popular film stocks (Portra, Ektar, Gold, Kodachrome, Superia, Pro 400H, Velvia, CineStill, Tri-X, HP5…) and films (Blade Runner 2049, Skyfall, The Matrix, Fury Road, Drive, Amélie, In the Mood for Love, Dune…), each with what the look is, how the settings get there, and how to shoot it. **Lab**: the preview stays on screen while the settings, in five tabs (Film, Color, Light, Tone, Detail), change it; film simulations are a scrolling strip of thumbnails of your picture, each in its look (like a phone camera's filter row), and grain and the effects are one-tap chips; **Library** starts from any recipe; the sample is a color chart (the 24 color-checker patches, eight skin tones, a grey ramp) or one of your photos, and a **vectorscope** in the manner of DaVinci Resolve's shows where every color lands, with the **skin-tone line** to check skin against; save the result to My recipes. Any recipe can be loaded into a slot. |
| **Equipment** | Total shots, shutter actuations against the rated shutter life, and all of the camera's usage counters: power-ons, operating, shooting and viewfinder time, viewfinder switches, flash, half-presses, OK and command-dial use, sensor cleanings, heat warnings and shutdowns, time spent with the sensor hot, battery, USB and lens counts. |
| **Backups** | Back up the camera's settings file, restore it to the same model, share it, delete it, or **import** a backup file (one shared from this app, or the camera's own file). Each backup is a ticket-style card: camera, firmware and date as labelled fields, the recipes inside below a tear line. |
| **Settings** | **Set the camera clock** (on by default, as XApp does). The camera's **Location sync** (see below), **location interval** and **Connect while power off** settings, written straight to the camera. **Log**: save, share, clear. |

The **LOG** button at the top of every screen saves the app's recording as a `.txt` file in
**Downloads** (on Android 9 and lower you pick where). The recording runs all the time and
survives restarts and crashes. It holds every Bluetooth exchange, what the app did, every error,
and the app, Android and phone versions. It holds no locations or passwords. If something looks
off, save it and send it.

### Loading a recipe into a slot

Pick a recipe (in the Library, the Lab or My recipes), tap **Load** and choose C1–C7. The app then
**always asks to back up first**: with the camera already on USB it downloads the backup over USB
right before writing; with the camera connected by Bluetooth it takes a normal backup; otherwise
over USB again. Either lands in **Backups** and
restores every setting, all seven slots included. You can also choose to load without one.

Then connect the camera to the phone with a **USB-C cable**, with the camera's USB connection mode
set to **USB RAW CONV./BACKUP RESTORE** (in its network/USB settings). While it's connected this way
the camera's menus are off. The app reads the slot first (kept for **Undo**), writes only the
settings that change, in the order the camera needs, writes the name, and reads everything back.
The report says what was written and what the camera refused and why. The usual one: **DR200 and
DR400 need ISO 250 / 500 or higher in that slot** (set the slot's ISO to Auto). **Undo** puts the
slot back as it was.

Over Bluetooth, loading a recipe means editing the camera's settings file and restoring it;
another app already does this on the X100VI. What's needed and the plan are in
[docs/bluetooth-recipes.md](docs/bluetooth-recipes.md).

What's possible, and how:

| | Bluetooth | USB-C cable |
|--|--|--|
| Read the slot names | yes, from the settings file (no backup is saved unless you ask) | yes |
| Read every setting of a slot | in the settings file, but its layout isn't mapped yet | **yes**, one setting at a time |
| Change one slot, or load a recipe into a chosen slot | only by editing the settings file and restoring it, which needs that layout and a test on the camera | **yes**, documented and reported working on an X100VI |
| See a recipe on a picture | the Lab (an approximation on the phone) | the camera develops a RAW with the recipe, exactly (**Develop on camera**) |

> Fujifilm says that using any program it hasn't licensed to connect to or control a camera voids
> the camera's limited warranty ([Fuji X Weekly, 2026-06-08](https://fujixweekly.com/2026/06/08/your-cameras-warranty-might-be-voided/)).
> That covers this app, XApp alternatives and every recipe uploader. Laws differ by country.

### Develop on camera

In the Lab, **Camera** renders the recipe on one of your RAW files with the camera's own
processor: exactly what the camera would make, not the phone's approximation. Pick a RAF this
camera shot (import it with Photos, or from anywhere on the phone), connect the camera by USB in
**USB RAW CONV./BACKUP RESTORE**, and the developed picture replaces the preview; the vectorscope
follows the camera's picture. From then on **every change develops on the camera by itself** once
the controls rest for a moment: the RAF is uploaded once, and each version takes about a second
on an X100VI. Hold the picture to see it as shot (the JPEG inside the RAF); without the camera,
the phone's approximation works on that same JPEG. **Save** keeps the camera's JPEG in
Pictures/Fuji Remote.

This is X RAW Studio's method: upload the RAF, patch the conversion profile (`0xD185`) with the
recipe, start a reduced-size conversion (`0xD183 = 0`) and fetch the JPEG. A conversion that
doesn't finish within 40 seconds can leave the camera stuck until it's switched off and on (with
the battery out if it won't switch off); the app never starts another on top of it.

### The Lab's preview

On the color chart or a photo from the phone, the Lab renders the recipe in a camera's order:
white balance and the film simulation's color in linear light, then the tone curve (its shape on
the perceptual scale, where the highlight and shadow settings live; black and white stay put, so
soft tones and DR200/DR400 never grey the whites), saturation, and back in sRGB the split toning,
the color chrome effects, clarity, sharpness and grain. D-range priority sets the tones itself, as
on the camera. It's an approximation: the camera's own result will differ. If measured 3D LUTs of
the film simulations are added (`app/src/main/assets/luts/<FILM_SIM>.cube`, e.g.
`CLASSIC_CHROME.cube`, fitted to the camera's own renderings), the Lab uses them in place of its
built-in approximation of that film simulation; none ship.

### Photos and remote over Wi-Fi

**Photos** and **Remote** on the Camera tab work like XApp's: the app asks the camera over
Bluetooth to start its Wi-Fi, reads the network's name and password, and joins it for this app
only (Android asks you to confirm; the phone keeps its normal connection for everything else).
A camera that doesn't know the phone yet asks on its screen whether to allow it: press **OK**
there (the app says so only when the camera is waiting; one that knows the phone answers at once).
The camera gives up its Wi-Fi about 45 seconds after starting it if nobody connects. The camera may close Bluetooth
while its Wi-Fi is on; the app reconnects Bluetooth directly when you close Photos or Remote.

- **Photos** lists the card, newest first, with the camera's own thumbnails. Select pictures and
  download them, or download the newest ten; they land in **Pictures/Fuji Remote** (RAW and video in
  Downloads). Every file is checked before it's kept (its full size; a JPEG's end marker), so a
  broken transfer never lands in your gallery. **Newest 10** skips pictures already downloaded;
  choosing a picture downloads it again, replacing the earlier copy. RAW files: the app asks the
  camera to list them too (its format filter, `0xD604`), but an X100VI keeps a RAW+JPEG pair as one
  picture and hands the RAW part out only through Fujifilm's extension commands, which the app
  can't use yet: for RAWs, use a card reader or the camera's USB card-reader mode for now.
- **Remote** fits on one screen: the live view (tap it to focus there); a readout laid out like a
  Hasselblad's rear screen (aperture and shutter speed large with ‹ › to step them, the exposure
  scale, ISO, mode, shots left, battery); a row of tiles like Leica's for film simulation, white
  balance, flash, timer and ISO; a **Focus** button (half press and hold; tap again to let go) and
  the shutter. The values
  follow the camera as its dials turn. A dial set to a value wins: the app shows it but can't
  change it, and in modes A, S and P the value the camera picks is dimmed. The tiles offer what XApp's
  remote offers, with XApp's names for every value, each from the values the camera accepts at
  that moment (Fujifilm's settings list, `0x902B`, as XApp reads it). A
  setting the camera doesn't offer (film simulation while a custom setting decides it, say) isn't
  listed, and every change is read back.
  Tapping the live view focuses there, on the camera's own focus grid (from its settings list,
  else the X100VI's 13 × 9). Taking a picture works as in XApp: the app stops asking the camera
  anything during the shot; when the camera says the picture is on the card (`0xC004`) and its
  preview is ready (`0xC001`), the app fetches that preview (Fujifilm's GetCapturePreview,
  `0x9022`), which is what lets the camera go on, and shows it over the live view for a moment.
  Left unfetched, the camera holds the shot for about 25 s. Closing mid-shot fetches it too, then
  ends the session properly before Android drops the camera's network. A connection that dies
  ends the page instead of failing every tap.

While the camera is plugged in by USB it answers Bluetooth backups with "busy" and won't start its
Wi-Fi, so the app says so and asks you to unplug it instead of retrying.

What Bluetooth alone can do: the shutter release (half press to focus, full press to shoot), the
clock, location, and the settings this app already writes. Fujifilm's Bluetooth service has no
ISO, shutter speed or aperture; those, and the live view, need the Wi-Fi remote.

### Location sync

Location sync is the camera's own setting. While it's on, the camera asks the phone for its
location every few seconds, and the app answers each request with the phone's GPS or network
location; that's how pictures get geotagged. Turning it on in Settings asks for location access
first. While it's off, the camera doesn't ask.

The app always listens for the requests, as XApp does: an X100VI only finishes its side of the
connection once a phone has subscribed to them (see *How it works*). Requests left unanswered
during a transfer made the camera drop the link in field logs, so without location access the app
says so once and suggests turning Location sync off.

### Layout

**Nova, the driver display**, as in the trip planner, SAB Monitor, LotoLab, Worldly and the TV launcher (the
`Nova_Visuals` repository). The page is **black**. Cards are **flat #111**, square, with #262626 hairlines between
rows; buttons and wells are square with a 1 px #333 line; icon-only actions are round, a 1 px #4D4D4D ring with a
light that runs once round it when pressed. Text is in greys from ink (#F2F2F2) down to label (#8F8F8F). There's
**one accent, clay** (#C18B68), for what's chosen and what's live: a switch's word, a chosen chip's word, the
exposure mark, the focus square, the slider, the last lit tick of the shutter-count ring. **Sage** (#AAA58C) means
fine and clay "needs a look", always with words. No glass, no glow, no gradients.

**The head** is a kicker (a square status dot and how the camera is reached, in spaced capitals) over the title, the
camera's name in big Bold capitals, and the log as a round button. While the camera is on Wi-Fi, the head still names
it and says how it's reached ("Remote · Wi-Fi"). **The tab bar** is black under a #333 line; the open tab is ink and
Bold, the others grey. Changing tab, a light glides along the line from the old tab to the new one and the page rises
into place, all within 1.2 s of the touch.

**Choices.** A **switch** (Camera / Library / Lab, the Lab's five groups, the Library's All / Film stocks / Cinema /
My recipes) is Nova's car mode selector: cells stepping black to grey, the lit frame (#B2B2B2 over a 6% white fill)
sliding to the choice with a glint running through it, the chosen word in clay and Bold; tap a word or swipe across.
A **set of choices** (grain, Color Chrome, dynamic range, the location interval) is a row of equal square cells across
the full width, in even rows when it needs more than one; the chosen one takes the lit frame and a clay word, never
resized. The page's main action is filled in ink with black words; the **shutter** is the lit round button, an ink
disc in a thin ring. Inputs are sunk wells whose line turns clay while you type. Big readings (the shutter count, the
remote's exposure, a backup's date) are ink figures in Bold. Something that can't be used shows at 40%.

**Everything lines up**: every shape fills its bounds exactly, so edges meet the page margins (16 dp) and gaps are
even. Status lights are small square dots, the remote's exposure scale is a row of ticks with the value in clay,
Equipment shows the shutter's actuations as a **ring of 60 ticks** lit in ink to the share of its rated life, and
backups are dated tickets with their recipes as chips. **Icons** are solid shapes with their details cut out, and
square-capped strokes, drawn in code. **Haptics**: buttons, rows and tabs tick; a switch's choice moving ticks as a
segment (Android 14 and up), following the phone's own touch-feedback setting.

### Look

Type is **Futura 100**: Text Medium for reading and Bold for titles, figures and what's chosen
(`app/src/main/assets/fonts/`). The drawing is Nova's Android classes, shared with LotoLab, Worldly and the TV
launcher: `Theme` (colours, type, haptics, flat cards, buttons), `Stage`, `Scene` (the accent) and `GlassBar` (the tab
bar and its glide); `Look`, `Optics`, `Lens` and `BackdropFrame` remain from the glass look and draw nothing now.
`ui/Nova.kt` is the app's way in, and `ui/Glass.kt` holds its own pieces (the lit frame, the shutter, the toggle, the
tick ring, the round button's ring). The layout keeps the restraint of medium-format camera software: generous
margins, big figures for the readings that matter, small labels and hairline rules.

The launcher icon is from Nova 2's **app icon family**, as the trip planner's, SAB Monitor's, LotoLab's, Worldly's and
the TV launcher's: on black, a rangefinder camera drawn in one light grey line (3.2 dp, square ends), its viewfinder
window in clay, and the light's small bright point at its top right. `python3 assets/make_icon.py` draws it (with
`assets/app_icon.py`, copied from `Nova_Visuals`), along with its themed-icon silhouette.

---

## Using the app

**First time (pairing):** on the camera, open **PAIRING REGISTRATION** in its Bluetooth /
smartphone settings. In the app, tap **Find camera** and pick the camera. Confirm the six-digit
code on the camera (**MENU/OK**, within about 30 s) and on the phone.

**Later:** tap your camera under **Paired cameras**, then switch the camera on (or off and on
again). A paired X100VI only advertises for a few seconds after it's switched on, so the app waits
for it.

> The phone's Bluetooth pairing is shared with XApp. If you pair with XApp afterwards, the camera
> may need to be paired with this app again.

---

## How it works

The camera is a Bluetooth LE GATT server; the phone is the client. All values are little-endian and
every write is a write with response. Every UUID, with its source, is in
[`FujiGatt.kt`](app/src/main/java/com/fujiapp/remote/ble/FujiGatt.kt).

- **Registration** (every connection, on a bonded link): read the 4-byte status from `f557d96b`,
  write this phone's identification number back, write the client name to `85b9163e`, then
  subscribe. On the pairing connection, the number is the camera's value with the last byte set to
  `0x20`. Afterwards it's **the number stored from that pairing**, as XApp does. In field logs the
  camera offered a changing value (`9a 8d 06`, `9c 8d 06`, …) and dropped the link when that was
  echoed back. After such a rejection it ignored transfer requests for 1–2 minutes. Writing the
  stored `65 48 26 20` worked every time.
- **Subscriptions** follow XApp's order: AP state and transfer state (indications), then date sync,
  **location sync**, camera name and logging setting. All of them matter. Without the location-sync
  subscription an X100VI 1.31 read its power switch as `00 00`, never asked for the time and left
  every shutter-count request unanswered; the moment it was subscribed, the power switch read
  `01 02` (on) and the camera asked for the time and the location. Transfers also wait (up to 5 s)
  for the camera to report its power switch.
- **Live status**: every readable characteristic is read on connect and on refresh. Power,
  connect-while-off, location settings and vital-data changes notify, and the screen updates
  as they arrive.
- **Clock**: when the camera asks (`DATE_SYNC_STATE = 1`), the app writes the 12-byte UTC and time
  zone packet to `c52edbce`.
- **Location**: when location sync is on, each request (`LOCATION_SYNC_STATE = 1`) gets the 23-byte
  packet on `0f36ec14` (latitude and longitude × 10⁷, altitude, speed, UTC time).
- **Remote release**: `7fcf49c6` takes `1` half press, `2` full press, `0` release.
- **Files** go through the file-transfer service `af854c2e` in 120-byte chunks:
  `u16 seq, u32 len, data`. `seq` counts from 0 and the last chunk is `0xFFFF`. Its data ends with
  the 16-bit sum of every data byte. Progress comes on `FILE_TRANSACTION_STATE` (`u16 state,
  u16 seq`): 1 start, 2 transferring, 3 file finished, 4 done, 0 error.
- **Every transfer** turns its notifications on at the start and off at the end, as XApp does.
  While they're on, the camera keeps the session open and answers the next request with "busy". A
  "busy" or unanswered request gets `FILE_TRANSFER_RESULT = 2` (cancel) and one more try.
- **Backup**: `BACKUP_REQUEST = 1` → `BACKUP_STATE = 1` → chunk size 120, index 0 → read a chunk on
  each state 1/2 → on state 3 check the sum, read the file name and size, then write
  `FILE_TRANSFER_RESULT = 3, 1`. The file is compressed settings data, about 2 KB on an X100VI.
- **Recipes**: the backup file is zlib data. Unpacked (70,524 bytes on an X100VI 1.31) it starts
  with `FUJIFILMX-BACKUP`, the format version (`0100`) and the model, and ends with the seven
  custom settings C1–C7, one 1 KB record each. A record starts with `0x15C` twice and holds the
  slot's name at `0x269` (25 characters). The other values in a record aren't mapped yet, so only
  the names are shown.
- **Shutter count**: the same download, started with `LOG_TRANSFER_REQUEST = 2`. It's read
  automatically once per connection. The file is JSON
  (`total_shot_count`, `rear_curtain_shutter_count`, `shutter_upper_limit_count`, …; 30 fields on
  an X100VI).
- **Restore**: `RESTORE_REQUEST = 1` → `RESTORE_STATE = 1` → chunk size 120, index 0,
  `FILE_INFORMATION` (`"backup.dat"` padded to 40 bytes + `u32 size`) → state 1 → write each chunk
  and wait for state 2 → state 3 means the camera has it all; write `FILE_TRANSFER_RESULT = 3`.
- **Custom setting slots over USB** (PTP, camera in USB RAW CONV./BACKUP RESTORE, vendor `0x04CB`):
  `0xD18C` selects the slot, `0xD18D` is its name (a PTP string, up to 25 characters) and
  `0xD18E`–`0xD1A4` its settings (16-bit; tones, color, sharpness and clarity signed ×10; NR a lookup;
  grain Off written as `1`, read back as `6`/`7`; DR Auto `0xFFFF`). Writes go D-Range Priority off
  before Dynamic Range, film simulation before toning, tones and color, Kelvin right after the white
  balance mode and the shifts after it, the name last; then everything is read back and compared by
  meaning. The backup over USB is `GetObjectInfo(0)` / `GetObject(0)`; it's stored compressed like a
  Bluetooth backup. Facts from [`zgrimz/fujifilm-ptp-reference`](https://github.com/zgrimz/fujifilm-ptp-reference)
  (CC BY 4.0), implemented independently.
- **Wi-Fi**: `600655e6` (function launch) takes `03 00` to browse and import or `04 00` for remote
  shooting; the camera answers on AP state (`a68e3f66`), 1 up, 0 busy. The network name is the
  camera name (`bf6dc9cf`), the password `e809256a` (never logged). Over TCP `192.168.0.1:55740` the
  same PTP containers as over USB follow an 82-byte init; after OpenSession the camera waits for OK
  (`0xDF00` in the event list `0xD212`). Import: client state `0xDF01 = 20`, the handle list
  `0xD621` (newest first on an X100VI, so sorted), `0xD226 = 2` (originals) as the import starts,
  then name/size/date through `GetObjectPropValue` (`0xDC07`/`0xDC04`/`0xDC08`); an X100VI answers
  those with "parameter not supported", so the app falls back to `GetObjectInfo` with `0xD227 = 1`
  (Fujifilm's packed layout: size an unaligned u32 at 13, name at 52). Thumbnails `GetThumb`, files
  `GetPartialObject` in 1 MB windows, each right after that picture's `GetObjectInfo` (standard
  layout on an X100VI over Wi-Fi too: the size is at 8): otherwise an
  X100VI never answers `GetThumb` (as libfuji notes for newer bodies). Remote: `0xDF00 = 6`, `0xDF01 = 22`, `InitiateOpenCapture`, the
  live view on port 55742 (18-byte header + JPEG per frame), the step operations
  `0x902C`/`0x902D`/`0x902E`, the event list polled every 0.6 s. Shutter speed is `0xD240` (top bits
  `10`: 1/(value/1000) s; otherwise value/1000 s), as XApp's remote shows it; focus is `LockS1Lock`
  `0x9026` with the point packed as aspect width, aspect height, column, row from `0xD17C` and its
  range, `UnlockS1Lock` `0x9027` to let go. After fuji-bridge (import, tested on an X100VI) and
  libfuji (remote); both MIT. Property codes and value formats read from XApp.
- **Recovery**: connecting retries up to 3 times, a dropped link reconnects on its own, and backups
  and shutter-count reads retry once on a fresh connection. A restore never retries on its own.

---

## Building

The APK is built in CI (GitHub Actions) with **AGP 8.13.2, Gradle 8.14.3, compileSdk 36, Java 17**.
Every push uploads `FujiRemote.apk` as a build artifact.

- **Via GitHub Actions:** push to a branch (or run the *Build APK* workflow manually). Download the
  `FujiRemote.apk` artifact from the run, then `adb install -r FujiRemote.apk`.
- **Locally** (needs the Android SDK): `./gradlew assembleRelease` →
  `app/build/outputs/apk/release/app-release.apk`.
- **Tests:** `./gradlew testReleaseUnitTest`.

### Stable signing (optional)

To publish to the `app-latest` release and keep a stable upgrade key, add one repository secret:
`FUJI_KEYSTORE_BASE64`, the keystore file as one line of base64 (`base64 -w0 release.jks`). The build
assumes the standard passwords `android` / alias `androiddebugkey`. A keystore with other values
also needs `FUJI_KEYSTORE_PASSWORD`, `FUJI_KEY_ALIAS` and `FUJI_KEY_PASSWORD`. Without the secret,
the APK is signed with a throwaway debug key. That's fine for sideloading, but it won't upgrade a
differently-signed install.

---

## Architecture

```
app/src/main/java/com/fujiapp/remote/
├── ble/
│   ├── FujiGatt.kt        Every service/characteristic UUID, with sources
│   ├── FujiProtocol.kt    Status ack, time/location packets, state decoding (pure, tested)
│   ├── FileTransfer.kt    Chunk format, checksum, restore encoding, state/result codes (pure, tested)
│   ├── GattClient.kt      Coroutine wrapper around BluetoothGatt (one operation at a time, retries)
│   ├── FujiCamera.kt      Registration, status, settings, shutter, backup, restore, shutter count
│   ├── CameraScanner.kt   Finds cameras by Fujifilm's company ID (0x04D8)
│   └── Bonding.kt         System pairing (numeric comparison)
├── model/                 CameraSnapshot (all raw values, decoded), CameraInfo, CameraVitals, BackupMeta,
│                          SettingsFile (the backup file: header and C1–C7 names, pure, tested)
├── recipe/                Recipe (every slot setting), BankCodec (USB values and write order, tested),
│                          RecipeLibrary (the 30 recipes), MyRecipes (saved from the Lab)
├── usb/                   Ptp (containers, tested), UsbCamera (USB host PTP: slots, backup), RecipeTransfer
├── wifi/                  FujiWifi (Fujifilm PTP over TCP: init, OK, gallery, import, remote, live view),
│                          WifiJoin (the camera's network, for this app only), WifiSession
├── preview/               RecipePreview (the Lab's approximate rendering, in linear light; tested), Lut3D and
│                          FilmLuts (measured film-simulation LUTs, when there are any), SampleScene (the
│                          color chart), Vectorscope (with the skin-tone line)
├── data/BackupStore.kt    Backups in app storage (.dat as received + .json metadata)
├── util/                  AppLog (recorder), LogExporter (Downloads), AppSettings, PhoneLocation
├── CameraSession.kt       Scan → connect → pair → register → live status / features / transfers
├── App.kt                 Holds the session, starts the recorder, records crashes
└── ui/                    Nova (the look's way in), Kit (view builders), Stage/Scene/Theme/GlassBar/Face
                           (Nova's drawing, from Worldly), MainActivity, RecipeFlow (load into a slot),
                           one class per screen
```

---

## References

- FUJIFILM XApp 2.7.6 for Android: static analysis for interoperability of the restore, vital-data
  and file-transfer sequences, the state values and the identification-number handling. Only
  identifiers, byte values and the order of operations were taken. No code or interface was
  copied, and nothing from the app is redistributed.
- [`sarmadjari/GeoShutter`](https://github.com/sarmadjari/GeoShutter): secure pairing, session
  setup, time and location packets, tested on an X100VI (`docs/fujifilm-protocol.md`)
- [`Th0rgal/fuji-bridge`](https://github.com/Th0rgal/fuji-bridge): the settings-backup download
- [`tiredboffin/fffw`](https://github.com/tiredboffin/fffw): per-model GATT tables and the shape of
  the vital-data JSON
- [`MaxRink/furble`](https://github.com/MaxRink/furble): firmware-checked UUID table and shutter values
- [`gkoh/furble`](https://github.com/gkoh/furble) and [`petabyt/libfuji`](https://github.com/petabyt/libfuji):
  the original Fujifilm BLE reverse-engineering
- FUJIFILM Camera Remote 4.10.2: characteristic names and value formats for camera information
- [`zgrimz/fujifilm-ptp-reference`](https://github.com/zgrimz/fujifilm-ptp-reference) (CC BY 4.0): the
  USB custom-slot properties, their encodings, the write order and refusal rules, the USB backup, and
  in-camera RAW conversion with the `0xD185` profile layout
- [`p5k369/grawji`](https://github.com/p5k369/grawji): that older bodies' settings backups carry a
  16-bit checksum the camera checks on restore (not found in the X100VI's; nothing copied)
- The recipes are this app's own, written after studying each film stock's and film's color
  (published analyses of the films' cinematography, film-stock comparisons); none is copied from a
  published recipe

## License

MIT. See [LICENSE](LICENSE).

This project is not affiliated with or endorsed by Fujifilm. "Fujifilm", "X100VI", and film
simulation names are trademarks of FUJIFILM Corporation, used here only to describe interoperability.
