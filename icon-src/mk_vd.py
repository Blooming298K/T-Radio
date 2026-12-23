
# -*- coding: utf-8 -*-
"""Emit Android VectorDrawable icon layers from the approved SVG geometry."""
import math, io, os
RES = r'C:\Users\LCK\Documents\deepseek-harness\default-workspace\tradio-android\app\src\main\res'
PROFILE=[0.314,0.573,0.722,0.826,0.902,0.952,0.984,1,1,0.984,0.952,0.902,0.826,0.722,0.573,0.314]
SIZE=302.0; CX=440.0; TOP=577-SIZE*0.486; STEP=SIZE*0.0610; H=SIZE*0.0301
BX,BY,TX,TY=320,350,790,254
L=math.hypot(TX-BX,TY-BY); ANG=-math.degrees(math.atan2(BY-TY,TX-BX))
BODY=(220,364,804,784); KNOBS=[(692,484,'o'),(692,660,'g')]; R=54.0
A='xmlns:android="http://schemas.android.com/apk/res/android" xmlns:aapt="http://schemas.android.com/aapt"'
def rr(x,y,w,h,r):
    r=min(r,w/2,h/2)
    return (f"M{x+r:.2f},{y:.2f} H{x+w-r:.2f} A{r:.2f},{r:.2f} 0 0 1 {x+w:.2f},{y+r:.2f} "
            f"V{y+h-r:.2f} A{r:.2f},{r:.2f} 0 0 1 {x+w-r:.2f},{y+h:.2f} H{x+r:.2f} "
            f"A{r:.2f},{r:.2f} 0 0 1 {x:.2f},{y+h-r:.2f} V{y+r:.2f} A{r:.2f},{r:.2f} 0 0 1 {x+r:.2f},{y:.2f} Z")
def circ(cx,cy,r):
    return f"M{cx-r:.2f},{cy:.2f} A{r:.2f},{r:.2f} 0 1 0 {cx+r:.2f},{cy:.2f} A{r:.2f},{r:.2f} 0 1 0 {cx-r:.2f},{cy:.2f} Z"
def ell(cx,cy,rx,ry):
    return f"M{cx-rx:.2f},{cy:.2f} A{rx:.2f},{ry:.2f} 0 1 0 {cx+rx:.2f},{cy:.2f} A{rx:.2f},{ry:.2f} 0 1 0 {cx-rx:.2f},{cy:.2f} Z"
def lin(x0,y0,x1,y1,stops):
    it=''.join(f'<item android:offset="{o}" android:color="{c}"/>' for o,c in stops)
    return (f'<aapt:attr name="android:fillColor"><gradient android:type="linear" '
            f'android:startX="{x0:.2f}" android:startY="{y0:.2f}" android:endX="{x1:.2f}" android:endY="{y1:.2f}">{it}</gradient></aapt:attr>')
def rad_unused(cx,cy,r,stops):
    it=''.join(f'<item android:offset="{o}" android:color="{c}"/>' for o,c in stops)
    return (f'<aapt:attr name="android:fillColor"><gradient android:type="radial" '
            f'android:centerX="{cx:.2f}" android:centerY="{cy:.2f}" android:radius="{r:.2f}">{it}</gradient></aapt:attr>')
def path(d,fill=None,alpha=None,stroke=None,sw=None,salpha=None,even=False,extra=''):
    s=f'<path android:pathData="{d}"'
    if even: s+=' android:fillType="evenOdd"'
    if fill and fill.startswith('<'): s+='>'+fill+'</path>'; return s
    if fill: s+=f' android:fillColor="{fill}"'
    if alpha is not None: s+=f' android:fillAlpha="{alpha}"'
    if stroke:
        if stroke.startswith('<'):
            s+=f' android:strokeWidth="{sw}"'+(f' android:strokeAlpha="{salpha}"' if salpha is not None else '')+'>'+stroke.replace('name="android:fillColor"','name="android:strokeColor"')+'</path>'; return s
        s+=f' android:strokeColor="{stroke}" android:strokeWidth="{sw}"'
        if salpha is not None: s+=f' android:strokeAlpha="{salpha}"'
    if not fill and not stroke: s+=' android:fillColor="#00000000"'
    return s+'/>'
def slats():
    out=[]
    for i,pf in enumerate(PROFILE):
        w=SIZE*pf; y=TOP+i*STEP; x=CX-w/2
        out.append(path(rr(x,y,w,H,H/2),lin(x,y,x,y+H,[(0,'#121A52'),(0.42,'#202A74'),(1,'#344096')])))
        out.append(path(rr(x+1,y+H-2.2,w-2,1.6,0.8),'#7E92D2',0.23))
    return '\n'.join(out)
def knobs():
    out=[]
    for cx,cy,k in KNOBS:
        out.append(path(circ(cx,cy,R+18),'#0A0E28',0.10)); out.append(path(circ(cx,cy,R+12),'#0A0E28',0.10)); out.append(path(circ(cx,cy,R+6),'#0A0E28',0.10))
        out.append(path(circ(cx,cy,R),lin(cx,cy-R,cx,cy+R,[(0,'#CDCFD7'),(1,'#696B76')])))
        out.append(path(circ(cx,cy,R-3),lin(cx-R,cy-R,cx+R,cy+R,[(0,'#FFFFFF'),(0.5,'#F9F8F9'),(0.82,'#E7E4E7'),(1,'#C6C2C8')]))); out.append(path(circ(cx-0.3*R,cy-0.35*R,0.35*R),'#FFFFFF',0.30))
        dy=cy-R*0.68
        g=[(0,'#FF966E'),(0.7,'#F06E47'),(1,'#DE4F2E')] if k=='o' else [(0,'#BEE678'),(0.7,'#8FC43F'),(1,'#6FA827')]
        out.append(path(circ(cx,dy,8),lin(cx-8,dy-8,cx+8,dy+8,g)))
        out.append(path(circ(cx-2,dy-2.5,3),'#FFFFFF',0.35))
    return '\n'.join(out)
def antenna():
    rod=path(rr(BX,BY-8,L-16,16,8),lin(BX,BY-8,BX,BY+8,[(0,'#5F617D'),(0.42,'#EEF0F6'),(0.72,'#8C8EA8'),(1,'#555773')]))
    tip=path(circ(BX+L-16,BY,16),lin(BX+L-32,BY-16,BX+L,BY+16,[(0,'#FCFCFE'),(0.45,'#BEC0CA'),(0.8,'#787A8C'),(1,'#505264')]))
    ball=path(circ(BX,BY,22),lin(BX-22,BY-22,BX+22,BY+22,[(0,'#FCFCFE'),(0.45,'#BEC0CA'),(0.8,'#787A8C'),(1,'#505264')]))
    return f'<group android:rotation="{ANG:.2f}" android:pivotX="{BX}" android:pivotY="{BY}">{rod}{tip}</group>{ball}'
def radio():
    bx,by,bx2,by2=BODY; w=bx2-bx; h=by2-by
    return f'''{antenna()}
{path(rr(bx,by,w,h,56),'#4A61D0')}
{path(rr(bx+1.5,by+1.5,w-3,h-3,54.5),stroke='#101842',sw=2,salpha=0.18)}
{path(rr(bx+3,by+3,w-6,h-6,53),stroke='#BECDDF',sw=2.4,salpha=0.10)}
{slats()}
{knobs()}'''
def silhouette():
    bx,by,bx2,by2=BODY
    d=rr(bx,by,bx2-bx,by2-by,56)
    for i,pf in enumerate(PROFILE):
        w=SIZE*pf; y=TOP+i*STEP; d+=' '+rr(CX-w/2,y,w,H,H/2)
    for cx,cy,_ in KNOBS:
        d+=' '+circ(cx,cy,R-6)+' '+circ(cx,cy-R*0.45,13)
    body=path(d,'#FFFFFF',even=True)
    ant=path(rr(BX,BY-8,L-16,16,8),'#FFFFFF')+' '+path(circ(BX+L-16,BY,16),'#FFFFFF')+' '+path(circ(BX,BY,22),'#FFFFFF')
    return body,ant
def wrap(vp,inner,size='108dp'):
    return f'<?xml version="1.0" encoding="utf-8"?>\n<vector {A} android:width="{size}" android:height="{size}" android:viewportWidth="{vp}" android:viewportHeight="{vp}">\n{inner}\n</vector>\n'
FG='<group android:translateX="54" android:translateY="54" android:scaleX="0.084375" android:scaleY="0.084375"><group android:translateX="-512" android:translateY="-530">'+radio()+'</group></group>'
io.open(os.path.join(RES,'drawable','ic_launcher_foreground.xml'),'w',encoding='utf-8').write(wrap(108,FG))
BG=path(rr(0,0,108,108,0),lin(0,0,0,108,[(0,'#F5EFE3'),(1,'#DFD6C1')]))
io.open(os.path.join(RES,'drawable','ic_launcher_background.xml'),'w',encoding='utf-8').write(wrap(108,BG))
body,ant=silhouette()
MONO='<group android:translateX="54" android:translateY="54" android:scaleX="0.084375" android:scaleY="0.084375"><group android:translateX="-512" android:translateY="-530">'+body+ant+'</group></group>'
io.open(os.path.join(RES,'drawable','ic_launcher_monochrome.xml'),'w',encoding='utf-8').write(wrap(108,MONO))
STAT='<group android:translateX="12" android:translateY="12.4" android:scaleX="0.03767" android:scaleY="0.03767"><group android:translateX="-512" android:translateY="-519">'+body+ant+'</group></group>'
io.open(os.path.join(RES,'drawable','ic_stat_radio.xml'),'w',encoding='utf-8').write(wrap(24,STAT,'24dp'))
print('vector drawables written')