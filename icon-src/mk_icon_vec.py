
# -*- coding: utf-8 -*-
"""Vector icon master + Android adaptive layers + notification silhouette."""
import math, io, os
WS = r'C:\Users\LCK\Documents\deepseek-harness\default-workspace\artifacts'
PROFILE = [0.314,0.573,0.722,0.826,0.902,0.952,0.984,1,1,0.984,0.952,0.902,0.826,0.722,0.573,0.314]
SIZE=302.0; CX=440.0; TOP=577-SIZE*0.486; STEP=SIZE*0.0610; H=SIZE*0.0301
BX,BY,TX,TY = 320,350,790,254
L = math.hypot(TX-BX,TY-BY); ANG = -math.degrees(math.atan2(BY-TY,TX-BX))
BODY=(220,364,804,784)
KNOBS=[(692,484,'o'),(692,660,'g')]; R=54.0

def slats():
    out=[]
    for i,pf in enumerate(PROFILE):
        w=SIZE*pf; y=TOP+i*STEP; x=CX-w/2
        out.append(f'<rect x="{x:.2f}" y="{y:.2f}" width="{w:.2f}" height="{H:.2f}" rx="{H/2:.2f}" fill="url(#slatG)"/>')
        out.append(f'<rect x="{x+1:.2f}" y="{y+H-2.2:.2f}" width="{w-2:.2f}" height="1.6" rx="0.8" fill="#7E92D2" opacity="0.23"/>')
    return '\n'.join(out)

def knobs():
    out=[]
    for cx,cy,kind in KNOBS:
        g='dotO' if kind=='o' else 'dotG'
        out.append(f'<circle cx="{cx}" cy="{cy}" r="{R+18}" fill="url(#knobSh)"/>')
        out.append(f'<circle cx="{cx}" cy="{cy}" r="{R}" fill="url(#ringG)"/>')
        out.append(f'<circle cx="{cx}" cy="{cy}" r="{R-3}" fill="url(#sphereG)"/>')
        dy=cy-R*0.68
        out.append(f'<circle cx="{cx}" cy="{dy:.2f}" r="8" fill="url(#{g})"/>')
        out.append(f'<circle cx="{cx-2}" cy="{dy-2.5:.2f}" r="3" fill="#FFFFFF" opacity="0.35"/>')
    return '\n'.join(out)

def antenna():
    return f'''<g transform="rotate({ANG:.2f} {BX} {BY})">
<rect x="{BX}" y="{BY-8}" width="{L-16:.2f}" height="16" rx="8" fill="url(#chromeG)"/>
<circle cx="{BX+L-16:.2f}" cy="{BY}" r="16" fill="url(#ballG)"/>
</g>
<circle cx="{BX}" cy="{BY}" r="22" fill="url(#ballG)"/>'''

def radio():
    return f'''{antenna()}
<rect x="{BODY[0]}" y="{BODY[1]}" width="{BODY[2]-BODY[0]}" height="{BODY[3]-BODY[1]}" rx="56" fill="#4A61D0"/>
<rect x="221.5" y="365.5" width="581" height="417" rx="54.5" fill="none" stroke="#101842" stroke-opacity="0.18" stroke-width="2"/>
<rect x="223" y="367" width="578" height="414" rx="53" fill="none" stroke="#BECDDF" stroke-opacity="0.10" stroke-width="2.4"/>
{slats()}
{knobs()}'''

DEFS = '''<defs>
<linearGradient id="bgG" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#F5EFE3"/><stop offset="1" stop-color="#DFD6C1"/></linearGradient>
<linearGradient id="slatG" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#121A52"/><stop offset="0.42" stop-color="#202A74"/><stop offset="1" stop-color="#344096"/></linearGradient>
<linearGradient id="chromeG" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#5F617D"/><stop offset="0.42" stop-color="#EEF0F6"/><stop offset="0.72" stop-color="#8C8EA8"/><stop offset="1" stop-color="#555773"/></linearGradient>
<radialGradient id="ballG" cx="0.35" cy="0.3" r="0.9"><stop offset="0" stop-color="#FCFCFE"/><stop offset="0.45" stop-color="#BEC0CA"/><stop offset="0.8" stop-color="#787A8C"/><stop offset="1" stop-color="#505264"/></radialGradient>
<radialGradient id="knobSh" cx="0.5" cy="0.5" r="0.5"><stop offset="0.72" stop-color="#0A0E28" stop-opacity="0.30"/><stop offset="0.86" stop-color="#0A0E28" stop-opacity="0.16"/><stop offset="1" stop-color="#0A0E28" stop-opacity="0"/></radialGradient>
<linearGradient id="ringG" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#CDCFD7"/><stop offset="1" stop-color="#696B76"/></linearGradient>
<radialGradient id="sphereG" cx="0.38" cy="0.32" r="0.95"><stop offset="0" stop-color="#FFFFFF"/><stop offset="0.5" stop-color="#F9F8F9"/><stop offset="0.82" stop-color="#E7E4E7"/><stop offset="1" stop-color="#C6C2C8"/></radialGradient>
<radialGradient id="dotO" cx="0.35" cy="0.3" r="0.9"><stop offset="0" stop-color="#FF966E"/><stop offset="0.7" stop-color="#F06E47"/><stop offset="1" stop-color="#DE4F2E"/></radialGradient>
<radialGradient id="dotG" cx="0.35" cy="0.3" r="0.9"><stop offset="0" stop-color="#BEE678"/><stop offset="0.7" stop-color="#8FC43F"/><stop offset="1" stop-color="#6FA827"/></radialGradient>
</defs>'''

master = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024" width="1024" height="1024">{DEFS}<rect width="1024" height="1024" fill="url(#bgG)"/>{radio()}</svg>'
io.open(os.path.join(WS,'icon_master.svg'),'w',encoding='utf-8').write(master)

fg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="432" height="432">{DEFS}<g transform="translate(54,54) scale(0.084375) translate(-512,-530)">{radio()}</g></svg>'
io.open(os.path.join(WS,'icon_foreground.svg'),'w',encoding='utf-8').write(fg)
bg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="432" height="432">{DEFS}<rect width="108" height="108" fill="url(#bgG)"/></svg>'
io.open(os.path.join(WS,'icon_background.svg'),'w',encoding='utf-8').write(bg)

# notification: flat white alpha silhouette, slats + knobs as negative space
sl = '\n'.join(f'<rect x="{CX-SIZE*pf/2:.2f}" y="{TOP+i*STEP:.2f}" width="{SIZE*pf:.2f}" height="{H:.2f}" rx="{H/2:.2f}" fill="black"/>' for i,pf in enumerate(PROFILE))
kn = '\n'.join(f'<circle cx="{cx}" cy="{cy}" r="{R-6}" fill="black"/>' for cx,cy,_ in KNOBS)
dots = '\n'.join(f'<circle cx="{cx}" cy="{cy-R*0.45:.2f}" r="13" fill="white"/>' for cx,cy,_ in KNOBS)
notif = f'''<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="96" height="96"><defs><mask id="m"><g transform="translate(12,12.4) scale(0.03767) translate(-512,-519)">
<rect x="{BODY[0]}" y="{BODY[1]}" width="{BODY[2]-BODY[0]}" height="{BODY[3]-BODY[1]}" rx="56" fill="white"/>
<g transform="rotate({ANG:.2f} {BX} {BY})"><rect x="{BX}" y="{BY-8}" width="{L-16:.2f}" height="16" rx="8" fill="white"/><circle cx="{BX+L-16:.2f}" cy="{BY}" r="16" fill="white"/></g>
<circle cx="{BX}" cy="{BY}" r="22" fill="white"/>
{sl}{kn}{dots}</g></mask></defs><rect width="24" height="24" fill="#FFFFFF" mask="url(#m)"/></svg>'''
io.open(os.path.join(WS,'icon_notification.svg'),'w',encoding='utf-8').write(notif)
io.open(os.path.join(WS,'icon_notification_color.svg'),'w',encoding='utf-8').write(notif.replace('fill="#FFFFFF" mask','fill="#4556A6" mask'))

def html(name, body, w, h, css=''):
    io.open(os.path.join(WS,name),'w',encoding='utf-8').write(f'<html><head><style>html,body{{margin:0;padding:0;background:transparent}}{css}</style></head><body>{body}</body></html>')
html('p_flat.html', '<img src="icon_master.svg" width="1024" height="1024">', 1024, 1024)
stack = '<div class="m"><img src="icon_background.svg" class="l"><img src="icon_foreground.svg" class="l"></div>'
html('p_circle.html', stack, 512, 512, '.m{position:relative;width:512px;height:512px;border-radius:50%;overflow:hidden}.l{position:absolute;left:0;top:0;width:512px;height:512px}')
html('p_squircle.html', stack, 512, 512, '.m{position:relative;width:512px;height:512px;border-radius:22%;overflow:hidden}.l{position:absolute;left:0;top:0;width:512px;height:512px}')
html('p_notif_color.html', '<div class="bar"><img src="icon_notification_color.svg" width="96" height="96"><img src="icon_notification_color.svg" width="48" height="48"><img src="icon_notification_color.svg" width="24" height="24"></div>', 400, 140, '.bar{display:flex;align-items:center;gap:40px;padding:22px 30px;background:#F5EFE3;height:96px}')
html('p_notif.html', '<div class="bar"><img src="icon_notification.svg" width="96" height="96"><img src="icon_notification.svg" width="48" height="48"><img src="icon_notification.svg" width="24" height="24"></div>', 400, 140, '.bar{display:flex;align-items:center;gap:40px;padding:22px 30px;background:#202124;height:96px}')
print('svgs+html written')
