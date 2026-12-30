"""Builds the NymLens GitHub Pages site in /workspace/work/nymlens/docs (local only until release).
Reuses the shared Nym site design (CSS, icon sprite, header/footer) from the NymBoard page.
Run after the APK is built: python3 site.py <apk path>
"""
import hashlib, io, os, re, shutil, sys
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
DOCS = os.path.join(ROOT, 'docs')
TPL_DIR = '/workspace/work/eveai2/sites-vc5/NymBoard/docs'   # shared Nym site design
sys.path.insert(0, HERE)
import icon  # noqa: E402

VERSION, VCODE = '1.2.0', 3
APK = sys.argv[1] if len(sys.argv) > 1 else '/workspace/work/release/NymLens-v1.2.0.apk'
CERT = '42a71ca8d059f63c3217782e3cc1ae13b80e500d11c772afcf7005b446701679'
data = open(APK, 'rb').read()
SIZE = len(data); SHA = hashlib.sha256(data).hexdigest(); MB = '%.1f MB' % (SIZE / 1048576)
REPO = 'https://github.com/ThePrime30/NymLens'
DL = '%s/releases/download/v%s/NymLens-v%s.apk' % (REPO, VERSION, VERSION)
SITE = 'https://theprime30.github.io/NymLens/'
DESC = ('NymLens is a free, private Android app that reads text from photos and translates it on your phone, '
        'offline after a one-time language download. Copy, share or search the text. No ads, no trackers.')
TITLE = 'NymLens — Read and Translate Text from Photos on Android (Offline)'

tpl = open(os.path.join(TPL_DIR, 'index.html')).read()
style = tpl[tpl.index('<style'):tpl.index('</style>') + len('</style>')]
b = tpl.index('<body>') + len('<body>')
sprite = tpl[b:tpl.index('</svg>', b) + len('</svg>')]
script = tpl[tpl.rindex('<script>'):tpl.rindex('</script>') + len('</script>')]

def i(name): return '<svg class="i" aria-hidden="true"><use href="#i-%s"/></svg>' % name

# Extra icons for this page, in the same stroke style as the sprite.
extra = ('<symbol id="i-scan" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">'
         '<path d="M4 8V6a2 2 0 012-2h2M16 4h2a2 2 0 012 2v2M20 16v2a2 2 0 01-2 2h-2M8 20H6a2 2 0 01-2-2v-2M8 9.5h8M8 12.5h8M8 15.5h5"/></symbol>'
         '<symbol id="i-copy" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">'
         '<rect x="8.5" y="8.5" width="11.5" height="11.5" rx="2"/><path d="M15.5 8.5V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7.5a2 2 0 002 2h2.5"/></symbol>'
         '<symbol id="i-search" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">'
         '<circle cx="10.5" cy="10.5" r="6.5"/><path d="M15.5 15.5L20 20"/></symbol>'
         '<symbol id="i-image" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">'
         '<rect x="3.5" y="4.5" width="17" height="15" rx="2.5"/><path d="M4 17l4.5-4.5 3 3 2-2 6 6"/><circle cx="15.5" cy="9" r="1.5"/></symbol>'
         '<symbol id="i-feather" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">'
         '<path d="M20 4c-7 0-12 5-12 12v4M8 16h6c3-2 5-6 6-12"/></symbol>')
sprite = sprite.replace('</svg>', extra + '</svg>', 1) if sprite.count('</svg>') == 1 else sprite[:-6] + extra + '</svg>'

FEATURES = [
    ('scan', 'Text from any photo', 'Take a photo or pick one from your gallery, or share an image to NymLens from another app. The text is read on your phone.'),
    ('copy', 'Select, copy, share', 'Tap words on the photo to pick just those, or press and hold the text to select. Copy or share it in one tap.'),
    ('translate', 'Translate offline', 'Translate into 50+ languages on your phone. Each language pack (about 30 MB) downloads once, after you agree, then works without internet.'),
    ('globe', 'Or translate on the web', 'Prefer Google Translate on the web? One tap opens it, and NymLens asks first because the text then goes online.'),
    ('search', 'Search the web', 'Search the text with Google, Bing or DuckDuckGo. Pick your site once in Settings; NymLens asks before anything goes online.'),
    ('layers', 'Many scripts', 'Latin letters plus Chinese, Japanese, Korean and Devanagari (Hindi). Auto picks the reader that fits your phone language.'),
    ('bolt', 'Simple camera', 'Sharp full-resolution photos, tap to focus and a flash switch. Nothing else in the way.'),
    ('feather', 'Small and light', 'Readers come through Google Play services, so the app stays small. No history is kept and no photos are stored.'),
]
FAQ = [
    ('Does NymLens upload my photos?', 'No. Text is read on your phone and photos are never uploaded or saved. The camera photo is deleted right after the text is read.'),
    ('Does translation work offline?', 'Yes. The first time you translate between two languages, NymLens asks to download their language packs (about 30 MB each). After that, translation runs on your phone without internet. English is built in.'),
    ('When does NymLens use the internet?', 'To download text readers (through Google Play services) and language packs once, and when you choose to search the text or open Google Translate on the web. With "Ask before anything goes online" on, NymLens asks before your text is sent to a website.'),
    ('Which languages can it read?', 'Latin letters (English, Spanish, French, German and many more), Chinese, Japanese, Korean and Devanagari (Hindi, Marathi, Nepali). Translation covers more than 50 languages.'),
    ('What do I need?', 'Android 8.0 or later on a 64-bit ARM phone, and Google Play services for the text readers.'),
    ('Does it scan QR codes?', 'No. NymLens 1.2.0 focuses on text: read, copy, translate and search.'),
    ('How do I update?', 'Download the new APK and install it over the old one. Every release is signed with the same key, so your settings are kept.'),
    ('Is NymLens open source?', 'Yes. The source code is on GitHub under the GNU GPL v3.'),
]
APPS = [
    ('nymbrows', 'NymBrows', 'Fast, private Android browser: ad and tracker blocking, translator, HLS video downloads, PiP and a liquid-glass design.',
     'https://github.com/ThePrime30/NymBrows/releases/download/v1.5.4/NymBrows-v1.5.4.apk', 'Download v1.5.4', 'https://theprime30.github.io/NymBrows/', 'https://github.com/ThePrime30/NymBrows'),
    ('nymboard', 'NymBoard', 'Private multi-language keyboard with no internet permission: a glass design, cursor control and clipboard pins.',
     'https://github.com/ThePrime30/NymBoard/releases/download/v1.0.8/NymBoard-v1.0.8.apk', 'Download v1.0.8', 'https://theprime30.github.io/NymBoard/', 'https://github.com/ThePrime30/NymBoard'),
    ('nymrec', 'NymRec', 'High-refresh-rate screen recorder: up to 144 fps through Shizuku, root or ADB, with internal audio and a floating bubble.',
     'https://github.com/ThePrime30/NymRec/releases/download/v1.2.1/NymRec-v1.2.1.apk', 'Download v1.2.1', 'https://theprime30.github.io/NymRec/', 'https://github.com/ThePrime30/NymRec'),
    ('eveai', 'eveAI', 'Free AI, no API key needed: answers with live web search and numbered sources. Send a photo and ask about it.',
     'https://github.com/ThePrime30/eveAI/releases/download/v2/eveAI-version-2.apk', 'Download version 2', 'https://theprime30.github.io/eveAI/', 'https://github.com/ThePrime30/eveAI'),
]

ld = ('{"@context": "https://schema.org", "@type": "SoftwareApplication", "name": "NymLens", "description": "%s", "url": "%s", '
      '"inLanguage": "en", "operatingSystem": "Android 8.0 (API 26) or later", "applicationCategory": "UtilitiesApplication", '
      '"softwareVersion": "%s", "fileSize": "%s", "downloadUrl": "%s", "license": "https://www.gnu.org/licenses/gpl-3.0.html", '
      '"offers": {"@type": "Offer", "price": "0", "priceCurrency": "USD"}, "author": {"@type": "Person", "name": "ThePrime30"}, "image": "%sassets/logo-512.png"}') % (
    DESC, SITE, VERSION, MB, DL, SITE)

head = '''<!doctype html>
<html lang="en" class="nojs">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>{T}</title>
<meta name="description" content="{D}">
<meta name="keywords" content="NymLens, NymLens APK, text from photo, image to text, OCR app Android, offline translator, translate photo text, copy text from image, ThePrime30">
<meta name="author" content="ThePrime30">
<meta name="theme-color" content="#0a0a0c">
<meta name="color-scheme" content="dark">
<meta name="robots" content="index,follow,max-image-preview:large">
<link rel="canonical" href="{S}">
<link rel="icon" type="image/png" sizes="32x32" href="assets/favicon-32.png">
<link rel="apple-touch-icon" href="assets/apple-touch-icon.png">
<meta property="og:type" content="website">
<meta property="og:site_name" content="NymLens">
<meta property="og:title" content="NymLens — read and translate text from photos">
<meta property="og:description" content="{D}">
<meta property="og:url" content="{S}">
<meta property="og:locale" content="en_US">
<meta property="og:image" content="{S}assets/og-image.png">
<meta property="og:image:width" content="1200">
<meta property="og:image:height" content="630">
<meta property="og:image:alt" content="NymLens: read and translate text from photos">
<meta name="twitter:card" content="summary_large_image">
<meta name="twitter:title" content="NymLens — read and translate text from photos">
<meta name="twitter:description" content="{D}">
<meta name="twitter:image" content="{S}assets/og-image.png">
<meta name="twitter:image:alt" content="NymLens: read and translate text from photos">
<meta name="twitter:creator" content="@xos71">
<script type="application/ld+json">{L}</script>
'''.format(T=TITLE, D=DESC, S=SITE, L=ld)

def card(ic, h, p): return '<article class="card glass"><span class="ci">%s</span><h3>%s</h3><p>%s</p></article>' % (i(ic), h, p)
def app(a):
    k, n, p, dl, dlt, web, gh = a
    return ('<article class="app glass"><img src="assets/apps/%s.webp" width="56" height="56" loading="lazy" decoding="async" alt="%s app icon"><div class="ab"><h3>%s</h3><p>%s</p>'
            '<div class="acts"><a class="btn sm pri" href="%s" rel="noopener">%s%s</a><a class="btn sm ghost" href="%s">Website</a><a class="btn sm ghost" href="%s" rel="noopener">GitHub</a></div></div></article>') % (
        k, n, n, p, dl, i('download'), dlt, web, gh)
def tile(href, ic, t, s, rel='noopener me'):
    r = ' rel="%s"' % rel if rel else ''
    return '<a class="tile glass" href="%s"%s><span class="ti">%s</span><span><strong>%s</strong><small>%s</small></span><svg class="go" aria-hidden="true"><use href="#i-arrow"/></svg></a>' % (href, r, i(ic), t, s)

MAIL = 'mailto:xos71@hotmail.com?subject=NymLens'
body = '''<body>{SPRITE}
<div id="splash" aria-hidden="true"><img src="assets/brand-n.webp" width="96" height="96" alt=""></div>
<div class="bgfx" aria-hidden="true"></div>
<a class="skip" href="#main">Skip to content</a>
<header class="bar"><div class="barin glass">
<a class="brand" href="./" aria-label="NymLens, home"><img src="assets/brand-n.webp" width="30" height="30" alt="Nym N logo"><span class="wm">Nym</span><span class="sep" aria-hidden="true"></span><span class="an">NymLens</span></a>
<nav class="nav" aria-label="Main"><a href="#features">Features</a><a href="#privacy">Privacy</a><a href="#install">Install</a><a href="#faq">FAQ</a></nav>
<a class="btn sm pri dl" href="{DL}" rel="noopener">{IDL}<span>Download</span></a>
</div></header>
<main id="main">
<section class="hero" aria-labelledby="hero-h"><div class="wrap">
<div class="appicon"><img src="assets/logo-192.webp" width="112" height="112" alt="NymLens app icon" fetchpriority="high"></div>
<p class="kicker"><span class="dot"></span>Free Android app</p>
<h1 id="hero-h">NymLens <span class="g">Read and translate text from photos</span></h1>
<p class="lead">Point your camera at text or pick a photo. NymLens reads the text <strong>on your phone</strong>, so you can copy, share, search or <strong>translate it offline</strong>.</p>
<div class="cta">
<a class="btn xl pri" href="{DL}" rel="noopener">{IDL}Download APK v{V}</a>
<a class="btn xl ghost" href="{REPO}/releases" rel="noopener">{IGH}Release notes</a>
</div>
<p class="ver">Version {V} · Android 8.0+ · {MB} · Installs from GitHub Releases</p>
<ul class="chips"><li>Free</li><li>No ads</li><li>No trackers</li><li>Offline translation</li></ul>
</div></section>

<section id="overview" class="rv" aria-labelledby="overview-h"><div class="wrap prose narrow">
<p class="eyebrow">Overview</p><h2 id="overview-h">What is NymLens?</h2>
<p>NymLens turns text in a photo into text you can use. Take a picture of a sign, a menu, a page or a screenshot, and NymLens reads it with on-device text recognition. Then <strong>copy</strong> it, <strong>share</strong> it, <strong>search</strong> it on the web, or <strong>translate</strong> it into 50+ languages.</p>
<p>Translation runs on your phone: each language pack is downloaded once, after you agree, and then works without internet. NymLens has no ads, no trackers, no account and no history, and it asks before anything goes online.</p>
</div></section>

<section id="features" class="rv" aria-labelledby="features-h"><div class="wrap">
<p class="eyebrow">Features</p><h2 id="features-h">Simple on purpose</h2>
<p class="sub">Read, copy, translate and search. Nothing else in the way.</p>
<div class="grid">{FEATURES}</div>
</div></section>

<section id="privacy" class="rv" aria-labelledby="privacy-h"><div class="wrap">
<div class="promise glass">
<div class="ph"><span class="ci big">{ISH}</span><div><p class="eyebrow">Privacy promise</p><h2 id="privacy-h">Your photos stay on your phone.</h2></div></div>
<ul class="pchips"><li>{ICK}Text read on your phone</li><li>{ICK}Offline translation</li><li>{ICK}No analytics</li><li>{ICK}No advertising SDK</li><li>{ICK}No account</li><li>{ICK}No history kept</li></ul>
<div class="prose">
<p>Text recognition and translation run on your phone. Photos are never uploaded or stored; the camera photo is deleted as soon as its text is read. ML Kit's usage-logging service is removed from the app.</p>
<p>The internet is used only to download the text readers (through Google Play services) and language packs once, and when you choose to search the text or open Google Translate on the web. With <strong>Ask before anything goes online</strong> on (the default), NymLens shows you what will be sent and where before your text leaves the phone.</p>
<p>Permissions: <strong>Camera</strong> (only while the camera screen is open) and <strong>Internet</strong> (for the downloads and web actions above). No storage permission: photos are opened with the system photo picker.</p>
</div>
</div>
</div></section>

<section id="install" class="rv" aria-labelledby="install-h"><div class="wrap">
<p class="eyebrow">Get started</p><h2 id="install-h">Install in a minute</h2>
<div class="duo">
<div class="card glass"><span class="ci">{IDL}</span><h3>Install</h3><ol class="steps">
<li>Download <a href="{DL}" rel="noopener">NymLens-v{V}.apk</a> on your phone.</li>
<li>Open the file. If Android asks, allow your browser or file manager to install unknown apps.</li>
<li>Open <strong>NymLens</strong> and allow the camera, or tap the gallery button to pick a photo.</li>
<li>Tap the round button to read the text. Switch to <strong>Translate</strong> to translate it.</li>
</ol></div>
<div class="card glass vt"><span class="ci">{ISH}</span><h3>Verify the download</h3>
<ul class="ticks"><li>Updates: install the new APK over the old one. Every release is signed with the same key, so your settings are kept.</li></ul>
<div class="tbl"><table><tbody>
<tr><td>Version</td><td>{V} (versionCode {VC})</td></tr>
<tr><td>Package</td><td><code>com.nymlens.app</code></td></tr>
<tr><td>Size</td><td>{SIZE} bytes ({MB})</td></tr>
<tr><td>SHA-256</td><td><code class="sha">{SHA}</code></td></tr>
<tr><td>Signing cert</td><td><code class="sha">{CERT}</code></td></tr>
<tr><td>Requires</td><td>Android 8.0 (API 26) or later, 64-bit ARM, Google Play services</td></tr>
</tbody></table></div></div>
</div>
</div></section>

<section id="faq" class="rv" aria-labelledby="faq-h"><div class="wrap narrow">
<p class="eyebrow">FAQ</p><h2 id="faq-h">Questions</h2>
{FAQ}
</div></section>

<section id="apps" class="rv" aria-labelledby="apps-h"><div class="wrap">
<p class="eyebrow">The Nym family</p><h2 id="apps-h">More from Nym</h2>
<p class="sub">Free Android apps from the same developer.</p>
<div class="apps">{APPS}</div>
</div></section>

<section id="community" class="rv" aria-labelledby="com-h"><div class="wrap">
<p class="eyebrow">Community</p><h2 id="com-h">Feedback and contact</h2>
<p class="sub">Questions, ideas or a bug report? Get in touch.</p>
<div class="tiles">{TILES}</div>
</div></section>
</main>
<footer class="foot"><div class="wrap">
<div class="fgrid">
<div class="fbrand"><a class="brand" href="./"><img src="assets/brand-n.webp" width="30" height="30" alt="Nym N logo" loading="lazy"><span class="wm">Nym</span></a><p>Free Android apps. No ads, no tracking.</p>
<div class="fsocial"><a href="https://www.instagram.com/_vexo69/" rel="noopener me" aria-label="Instagram @_vexo69">{IIG}</a><a href="https://x.com/xos71" rel="noopener me" aria-label="X @xos71">{IX}</a><a href="{MAIL}" aria-label="Email xos71@hotmail.com">{IMAIL}</a><a href="{REPO}" rel="noopener" aria-label="NymLens on GitHub">{IGH}</a></div></div>
<nav aria-label="More from Nym"><h3>More from Nym</h3><ul><li><a href="https://theprime30.github.io/NymBrows/">NymBrows</a></li><li><a href="https://theprime30.github.io/NymBoard/">NymBoard</a></li><li><a href="https://theprime30.github.io/NymRec/">NymRec</a></li><li><a href="https://theprime30.github.io/eveAI/">eveAI</a></li></ul></nav>
<nav aria-label="NymLens"><h3>NymLens</h3><ul><li><a href="{DL}" rel="noopener">Download v{V}</a></li><li><a href="{REPO}/releases" rel="noopener">Release notes</a></li><li><a href="{REPO}/issues" rel="noopener">Report a bug</a></li><li><a href="{REPO}" rel="noopener">GitHub</a></li></ul></nav>
<nav aria-label="Contact"><h3>Contact</h3><ul><li><a href="https://x.com/xos71" rel="noopener me">X @xos71</a></li><li><a href="https://www.instagram.com/_vexo69/" rel="noopener me">Instagram @_vexo69</a></li><li><a href="{MAIL}">xos71@hotmail.com</a></li></ul></nav>
</div>
<div class="legal"><span>© 2026 Nym. Made by ThePrime30.</span><span>Not affiliated with Google; Android is a trademark of Google LLC.</span></div>
</div></footer>
{SCRIPT}
</body>
</html>
'''.format(SPRITE=sprite, DL=DL, IDL=i('download'), IGH=i('github'), ISH=i('shield'), ICK=i('check'), IIG=i('instagram'), IX=i('x'), IMAIL=i('mail'),
           V=VERSION, VC=VCODE, MB=MB, SIZE='{:,}'.format(SIZE), SHA=SHA, CERT=CERT, REPO=REPO, MAIL=MAIL, SCRIPT=script,
           FEATURES=''.join(card(*f) for f in FEATURES),
           FAQ=''.join('<details class="glass"><summary>%s</summary><p>%s</p></details>' % q for q in FAQ),
           APPS=''.join(app(a) for a in APPS),
           TILES=tile('https://x.com/xos71', 'x', 'X', '@xos71') + tile('https://www.instagram.com/_vexo69/', 'instagram', 'Instagram', '@_vexo69')
                 + tile(MAIL, 'mail', 'Email', 'xos71@hotmail.com', rel='') + tile(REPO + '/issues', 'github', 'GitHub Issues', 'Report a bug', rel='noopener'))

html = head + style + '\n<script>document.documentElement.className=\'js\';</script>\n</head>\n' + body

# ---- write docs/ ----
if os.path.exists(DOCS): shutil.rmtree(DOCS)
os.makedirs(os.path.join(DOCS, 'assets', 'apps'))
open(os.path.join(DOCS, 'index.html'), 'w').write(html)
open(os.path.join(DOCS, '.nojekyll'), 'w').close()
open(os.path.join(DOCS, 'robots.txt'), 'w').write('User-agent: *\nAllow: /\n\nSitemap: %ssitemap.xml\n' % SITE)
open(os.path.join(DOCS, 'sitemap.xml'), 'w').write('<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n  <url>\n    <loc>%s</loc>\n    <lastmod>2026-12-30</lastmod>\n  </url>\n</urlset>\n' % SITE)
shutil.copytree(os.path.join(TPL_DIR, 'assets', 'fonts'), os.path.join(DOCS, 'assets', 'fonts'))
shutil.copy(os.path.join(TPL_DIR, 'assets', 'brand-n.webp'), os.path.join(DOCS, 'assets'))
for k in ['nymbrows', 'nymboard', 'nymrec', 'eveai']:
    shutil.copy(os.path.join(TPL_DIR, 'assets', 'apps', k + '.webp'), os.path.join(DOCS, 'assets', 'apps'))

import cairosvg
from PIL import Image, ImageDraw, ImageFont
def render(px, shape='squircle'):
    return Image.open(io.BytesIO(cairosvg.svg2png(bytestring=icon.svg(shape=shape, size=px).encode()))).convert('RGBA')
sq = render(512)
sq.save(os.path.join(DOCS, 'assets', 'logo-512.png'), optimize=True)
s192 = sq.resize((192, 192), Image.LANCZOS)
s192.save(os.path.join(DOCS, 'assets', 'logo-192.png'), optimize=True)
s192.save(os.path.join(DOCS, 'assets', 'logo-192.webp'), quality=90, method=6)
full = Image.open(io.BytesIO(cairosvg.svg2png(bytestring=icon.svg(full=True, size=180).encode()))).convert('RGB')
# apple-touch: full-bleed square (iOS rounds it)
Image.open(io.BytesIO(cairosvg.svg2png(bytestring=icon.svg(size=180).replace('clip-path="url(#m)"', '').encode()))).convert('RGB').save(os.path.join(DOCS, 'assets', 'apple-touch-icon.png'), optimize=True)
render(64).resize((32, 32), Image.LANCZOS).save(os.path.join(DOCS, 'assets', 'favicon-32.png'), optimize=True)
app112 = render(224).resize((112, 112), Image.LANCZOS)
app112.save(os.path.join(DOCS, 'assets', 'apps', 'nymlens.webp'), quality=90, method=6)   # same size/format as the other app cards
# og-image 1200x630
og = Image.new('RGB', (1200, 630), (10, 10, 12))
grad = Image.new('RGB', (1200, 630))
dr = ImageDraw.Draw(grad)
for y in range(630):
    t = y / 629
    dr.line([(0, y), (1200, y)], fill=(int(14 + 16 * t), int(16 + 4 * t), int(36 + 40 * t)))
og = grad
og.paste(render(300), (110, 165), render(300))
F = '/opt/deckbuild/fonts/Inter-SemiBold.ttf'; R = '/opt/deckbuild/fonts/Inter-Regular.ttf'
d = ImageDraw.Draw(og)
d.text((470, 205), 'NymLens', font=ImageFont.truetype(F, 96), fill=(238, 242, 247))
d.text((474, 330), 'Read and translate text from photos', font=ImageFont.truetype(R, 40), fill=(196, 168, 250))
d.text((474, 395), 'On your phone. Offline translation. No ads.', font=ImageFont.truetype(R, 32), fill=(179, 191, 205))
og.save(os.path.join(DOCS, 'assets', 'og-image.png'), optimize=True)
print('docs written:', DOCS, SIZE, SHA)
