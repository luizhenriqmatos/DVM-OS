"""Regressão do preview local com Chromium e Playwright já disponíveis no ambiente."""
import re
import sys
from pathlib import Path
from playwright.sync_api import sync_playwright

URL = 'http://localhost:4173'
OUTPUT = Path(sys.argv[1]) if len(sys.argv) > 1 else None


def luminance(color):
    channels = [int(x) / 255 for x in re.findall(r'\d+', color)]
    assert len(channels) == 3, color
    linear = [x / 12.92 if x <= .04045 else ((x + .055) / 1.055)**2.4 for x in channels]
    return sum(a * b for a, b in zip(linear, [.2126, .7152, .0722]))


def contrast(color, background, minimum=3):
    low, high = sorted(map(luminance, [color, background]))
    ratio = (high + .05) / (low + .05)
    print(color, background, round(ratio, 2))
    assert ratio >= minimum


def verify(browser, width, height):
    page = browser.new_page(viewport={'width': width, 'height': height})
    page.set_default_timeout(5000)
    key = page.keyboard.press
    errors = []
    page.on('pageerror', lambda error: errors.append(str(error)))

    def style(selector, prop, pseudo=None):
        return page.locator(selector).first.evaluate(
            '(el, args) => getComputedStyle(el, args[1])[args[0]]', [prop, pseudo])

    def focused(selector, background, ring=None):
        page.wait_for_selector(selector + ':focus')
        target = ring or selector
        assert style(target, 'outlineStyle') == 'solid'
        assert style(target, 'outlineWidth') == '3px'
        contrast(style(target, 'outlineColor'), background)

    def capture(name):
        assert page.evaluate('document.documentElement.scrollWidth <= innerWidth')
        if OUTPUT:
            page.screenshot(path=OUTPUT / f'{width}-{name}.png')

    page.goto(URL)
    page.wait_for_selector('.card')
    assert page.locator('.card').count() == 11
    capture('inicio')
    base = style('html', 'backgroundColor')
    white = style('label', 'backgroundColor')
    border = style('label', 'borderTopColor')
    contrast(border, base)
    contrast(border, white)
    contrast(style('input', 'color', '::placeholder'), white, 4.5)
    key('Tab')
    focused('.skip', white)
    capture('salto')
    key('Enter')
    focused('main', base)
    key('Tab')
    focused('input', base, 'label')
    capture('pesquisa')
    page.keyboard.type('manutencao')
    assert page.locator('.card').count() == 1
    page.locator('input').fill('')
    key('Tab')
    focused('.card', base)
    contrast(style('.card', 'outlineColor'), style('.card', 'backgroundColor'))
    capture('cartao')
    key('Enter')
    page.wait_for_selector('h1:text("DVM Assets")')
    focused('main', base)
    capture('assets')
    page.goto(URL + '/ausente')
    page.wait_for_selector('h1:text("Página não encontrada")')
    capture('404')
    page.get_by_text('Voltar ao início').click()
    page.wait_for_selector('.card')
    key('Shift+Tab')
    focused('header button', white, 'header button:focus')
    if width < 1024:
        key('Enter')
        focused('dialog button', style('dialog .rail', 'backgroundColor'))
        capture('menu')
        key('Escape')
        page.wait_for_selector('dialog', state='hidden')
        focused('[aria-label="Abrir menu"]', white)
        key('Enter')
        page.wait_for_selector('dialog[open]')
        page.set_viewport_size({'width': 1440, 'height': 900})
        page.wait_for_selector('dialog', state='hidden')
        focused('[aria-label="Alternar menu lateral"]', white)
        capture('apos-resize-1440')
    else:
        key('Shift+Tab')
        focused('aside a', style('aside', 'backgroundColor'), 'aside a:focus')
        capture('menu')
    assert not errors, errors
    print(width, 'OK')
    page.close()


with sync_playwright() as pw:
    chromium = pw.chromium.launch(executable_path='/usr/bin/chromium')
    print(chromium.version)
    for size in [(1440, 900), (768, 1024), (360, 800)]:
        verify(chromium, *size)
    chromium.close()
