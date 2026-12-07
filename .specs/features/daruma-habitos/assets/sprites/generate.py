import json, math
OUT='3b2a2a'
class Spr:
    def __init__(s,N): s.N=N; s.g=[[None]*N for _ in range(N)]
    def ell(s,cx,cy,rx,ry): return {(x,y) for y in range(s.N) for x in range(s.N) if ((x+.5-cx)/rx)**2+((y+.5-cy)/ry)**2<=1}
    def tri(s,a,b,c):
        def sd(p,q,r): return (p[0]-r[0])*(q[1]-r[1])-(q[0]-r[0])*(p[1]-r[1])
        m=set()
        for y in range(s.N):
            for x in range(s.N):
                p=(x+.5,y+.5); d=[sd(p,a,b),sd(p,b,c),sd(p,c,a)]
                if not (min(d)<0 and max(d)>0): m.add((x,y))
        return m
    def stroke(s,pts,r):
        m=set()
        for (a,b),(c,d) in zip(pts,pts[1:]):
            n=int(max(abs(c-a),abs(d-b))*3)+1
            for i in range(n+1):
                t=i/n; m|=s.ell(a+(c-a)*t,b+(d-b)*t,r,r)
        return m
    def paint(s,mask,c,outline=False,shade=None,ctr=None):
        for (x,y) in mask:
            if 0<=x<s.N and 0<=y<s.N: s.g[y][x]=c
        if shade:
            cx,cy,rx,ry=ctr
            for (x,y) in mask:
                if (x+.5-cx)/rx*0.6+(y+.5-cy)/ry*0.8>0.75: s.g[y][x]=shade
        if outline:
            for (x,y) in mask:
                if any((x+dx,y+dy) not in mask for dx,dy in ((1,0),(-1,0),(0,1),(0,-1))): s.g[y][x]=OUT
    def px(s,pts,c):
        for (x,y) in pts: s.g[y][x]=c
    def rect(s,x0,y0,w,h,c): s.px([(x,y) for x in range(x0,x0+w) for y in range(y0,y0+h)],c)
    def svg(s,desc):
        rs=[]
        for y in range(s.N):
            x=0
            while x<s.N:
                c=s.g[y][x]
                if c is None: x+=1; continue
                x2=x
                while x2+1<s.N and s.g[y][x2+1]==c: x2+=1
                rs.append(f"<rect x='{x}' y='{y}' width='{x2-x+1}' height='1' fill='%23{c}'/>"); x=x2+1
        return (f"<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 {s.N} {s.N}' fill='none' stroke='currentColor' stroke-width='2.5' stroke-linecap='round' stroke-linejoin='round'>"
                f"<desc>{desc}</desc><g id='sprite' stroke='none'>{''.join(rs)}</g></svg>")

PAL={'cat':dict(B='f0a35e',D='c9743a',C='fbe9d4',P='f4a7b4',N='e98a9a'),
     'dog':dict(B='e0a96d',D='b98149',C='f6e3c6',P='f4a7b4',N='2a2030',E2='8a5a32')}
E='2a2030'; W='ffffff'; Z='7d8fb3'

def emote(s,state,k):
    ox=int(29*k); oy=int(2*k)
    if state=='cansado':  # low battery
        w=int(round(8*k)); h=int(round(5*k))
        box={(x,y) for x in range(ox,ox+w) for y in range(oy,oy+h)}
        s.paint(box,'fdf6e3',True)
        s.rect(ox+w,oy+h//2-1,max(1,int(k)),2,OUT)
        s.rect(ox+1,oy+1,max(1,int(k*1.4)),h-2,'d9534f')
    elif state=='estressado':
        cloud=s.ell(33*k,5*k,5*k,2.6*k)|s.ell(30.5*k,6*k,3*k,2*k)|s.ell(35.5*k,6*k,3*k,2*k)
        s.paint(cloud,'9a95a3',True)
        bolt=[(32,8),(33,9),(32,10)] if k==1 else [(48,12),(49,12),(49,13),(50,14),(49,15),(48,16)]
        s.px(bolt,'f2c14e')
    elif state=='orgulhoso' and k==1:  # small star
        star={(33,1)}|{(x,2) for x in (32,33,34)}|{(x,3) for x in range(30,37)}|{(x,4) for x in range(31,36)}|{(x,5) for x in (31,32,34,35)}|{(31,6),(35,6)}
        s.paint(star,'f2c14e',True)
    elif state=='descansado' and k==1:  # a calm "z"
        s.px([(30,3),(31,3),(32,3),(33,3),(32,4),(31,5),(30,6),(31,6),(32,6),(33,6)],Z)
        s.px([(35,1),(36,1),(37,1),(36,2),(35,3),(36,3),(37,3)],Z)

def build(animal,state,k):
    N=int(round(40*k)); s=Spr(N); p=PAL[animal]
    sag = 1 if state=='cansado' else 0  # slumped head
    # tail
    if animal=='cat': tp=[(27.5,35),(30,33),(31.5,30),(32,28)]
    else: tp=[(28.5,33.5),(30.5,31),(32,28)]
    tail=s.stroke([(a*k,b*k) for a,b in tp],1.4 if k==1 else 0.9*k)
    s.paint(tail,p['B'],True)
    # body
    bc=(20*k,31.5*k,8.5*k,6.5*k); s.paint(s.ell(*bc),p['B'],True,p['D'],bc)
    s.paint(s.ell(20*k,32.5*k,4*k,4*k),p['C'])
    for cx in (15.5,24.5): s.paint(s.ell(cx*k,37.5*k,2.6*k,1.6*k),p['C'],True)
    hy=(20 if animal=='cat' else 19.5)*k+sag*k
    if animal=='cat':
        dr=2.5 if state=='cansado' else 0
        ears=[((10,16),(12,7+dr),(18,12)),((30,16),(28,7+dr),(22,12))]
        inner=[((12.5,14),(13,10+dr),(16.5,12.5)),((27.5,14),(27,10+dr),(23.5,12.5))]
        em=set()
        for t in ears: em|=s.tri(*[(a*k,b*k+sag*k) for a,b in t])
        s.paint(em,p['B'],True)
        for t in inner: s.px(s.tri(*[(a*k,b*k+sag*k) for a,b in t]),p['P'])
    hc=(20*k,hy,(10.5 if animal=='cat' else 10)*k,8*k)
    s.paint(s.ell(*hc),p['B'],True,p['D'],hc)
    if animal=='dog':
        dy=(3 if state=='cansado' else 0)
        for cx in (9.5,30.5): s.paint(s.ell(cx*k,(19+dy)*k+sag*k,2.8*k,5.5*k),p['E2'],True)
    my=hy+(3.5 if animal=='cat' else 4)*k
    s.px(s.ell(20*k,my,(3.6 if animal=='cat' else 4.6)*k,(2.4 if animal=='cat' else 3)*k),p['C'])
    face(s,animal,state,k,hy,p)
    emote(s,state,k)
    return s

def face(s,animal,state,k,hy,p):
    o=int(round(hy))-int(round(20*k))   # vertical offset vs base layout
    if k==1:
        ey=19+o if animal=='cat' else 18+o
        L,R=14,24
        if animal=='cat':
            s.px([(19,13+o),(19,14+o),(20,13+o),(20,14+o),(17,14+o),(22,14+o)],p['D'])
            s.px([(11,21+o),(12,21+o),(28,21+o),(27,21+o)],p['D'])
            s.px([(19,22+o),(20,22+o)],p['N'])
            bl=23+o
        else:
            s.px([(19,22+o),(20,22+o),(19,23+o),(20,23+o)],E)
            s.px([(x,26) for x in range(14,27)],'d9534f'); s.px([(19,27),(20,27)],'f2c14e')
            bl=24+o
        s.px([(L-1,bl),(L,bl),(R+1,bl),(R+2,bl)] if animal=='cat' else [(L,bl),(L+1,bl),(R+1,bl),(R+2,bl)],p['P'])
        my=24+o if animal=='cat' else 25+o
        if state=='normal':
            for x0 in (L,R):
                s.px([(x0,ey),(x0+1,ey),(x0,ey+1),(x0+1,ey+1),(x0,ey+2),(x0+1,ey+2)],E); s.px([(x0,ey)],W)
            s.px([(18,my),(21,my),(19,my+1),(20,my+1)],E)
            if animal=='dog': s.px([(19,my+1),(20,my+1)],'f08a9a'); s.px([(18,my),(21,my)],E)
        elif state=='cansado':
            for x0 in (L,R):
                s.px([(x0-1,ey+1),(x0,ey+1),(x0+1,ey+1),(x0+2,ey+1)],E)   # heavy lid
                s.px([(x0,ey+2),(x0+1,ey+2)],E)                          # half pupil
                s.px([(x0,ey+3),(x0+1,ey+3)],p['D'])                     # eye bags
            s.px([(19,my),(20,my)],E); s.px([(19,my+1),(20,my+1)],'5a3a3a')
        elif state=='estressado':
            for x0 in (L,R): s.px([(x0,ey+1),(x0+1,ey+1),(x0,ey+2),(x0+1,ey+2)],E)
            s.px([(L-1,ey-1),(L,ey-1),(L+1,ey-2)],E); s.px([(R+2,ey-1),(R+1,ey-1),(R,ey-2)],E)
            s.px([(17,my+1),(18,my),(19,my),(20,my),(21,my),(22,my+1)],E)
            s.px([(31,13+o),(31,14+o),(30,15+o),(31,15+o),(32,15+o),(31,16+o)],'8ec5e8')
        elif state in ('feliz','orgulhoso'):
            for x0 in (L,R):
                s.px([(x0,ey),(x0+1,ey),(x0,ey+1),(x0+1,ey+1),(x0,ey+2),(x0+1,ey+2)],E); s.px([(x0,ey),(x0+1,ey+1)],W)
            s.px([(17,my),(18,my+1),(19,my+1),(20,my+1),(21,my+1),(22,my)],E)
            if state=='feliz': s.px([(19,my+2),(20,my+2)],'f08a9a')
            else: s.px([(L-1,ey-2),(L,ey-2),(R+1,ey-2),(R+2,ey-2)],p['D'])   # proud lifted brows
        else:  # descansado: soft closed eyes, calm smile
            for x0 in (L,R): s.px([(x0-1,ey+1),(x0,ey+2),(x0+1,ey+2),(x0+2,ey+1)],E)
            s.px([(18,my),(19,my+1),(20,my+1),(21,my)],E)
    else:  # 48 version, hand-tuned on a 60 grid
        cy=int(round(hy))           # head centre row
        L,R=21,36                   # eye left columns (3 wide)
        ey=cy-2
        if animal=='cat':
            s.px([(28,cy-11),(28,cy-10),(28,cy-9),(29,cy-11),(29,cy-10),(31,cy-11),(31,cy-10),(31,cy-9),(30,cy-11),(30,cy-10),(25,cy-9),(34,cy-9)],p['D'])
            s.px([(17,cy+1),(18,cy+1),(19,cy+1),(17,cy+3),(18,cy+3),(42,cy+1),(41,cy+1),(40,cy+1),(42,cy+3),(41,cy+3)],p['D'])
            s.px([(28,cy+3),(29,cy+3),(30,cy+3),(31,cy+3),(29,cy+4),(30,cy+4)],p['N'])
            my=cy+5
        else:
            s.px([(28,cy+3),(29,cy+3),(30,cy+3),(31,cy+3),(28,cy+4),(29,cy+4),(30,cy+4),(31,cy+4),(29,cy+5),(30,cy+5)],E)
            s.px([(29,cy+3)],'6a6070')
            s.px([(x,int(39*1.5)-20) for x in range(21,39)],'d9534f'); s.px([(x,int(39*1.5)-20+y) for x in range(20,40) for y in (1,)],'d9534f')
            s.rect(29,int(39*1.5)-18,2,2,'f2c14e')
            my=cy+7
        s.px([(x,cy+3) for x in (18,19,20)]+[(x,cy+3) for x in (39,40,41)],p['P'])
        if state=='normal':
            for x0 in (L,R):
                s.rect(x0,ey,3,4,E); s.rect(x0,ey,1,1,W); s.px([(x0+1,ey)],W); s.px([(x0+2,ey+3)],'5a5070')
            s.px([(26,my),(33,my),(27,my+1),(28,my+1),(31,my+1),(32,my+1),(29,my),(30,my)],E)
            if animal=='dog': s.rect(28,my+1,4,2,'f08a9a'); s.px([(28,my+1),(31,my+1)],E)
        elif state=='cansado':
            for x0 in (L,R):
                s.px([(x,ey+1) for x in range(x0-1,x0+4)],E)      # heavy lid
                s.rect(x0,ey+2,3,2,E); s.px([(x0,ey+2)],W)
                s.px([(x,ey+4) for x in range(x0,x0+3)],p['D'])    # bags
            s.px([(28,my),(29,my),(30,my),(31,my)],E); s.rect(28,my+1,4,1,'5a3a3a'); s.px([(28,my+1),(31,my+1)],E); s.px([(29,my+2),(30,my+2)],E)
        elif state=='estressado':
            for x0 in (L,R): s.rect(x0,ey+1,3,3,E); s.px([(x0,ey+1)],W)
            s.px([(L-1,ey-1),(L,ey-1),(L+1,ey-2),(L+2,ey-2)],E); s.px([(R+3,ey-1),(R+2,ey-1),(R+1,ey-2),(R,ey-2)],E)
            s.px([(25,my+1),(26,my),(27,my),(28,my),(29,my),(30,my),(31,my),(32,my),(33,my),(34,my+1)],E)
            s.px([(47,cy-7),(47,cy-6),(46,cy-5),(47,cy-5),(48,cy-5),(46,cy-4),(47,cy-4),(48,cy-4),(47,cy-3)],'8ec5e8')

DESC={'feliz':'feliz: olhos abertos e sorriso largo','orgulhoso':'orgulhoso: sobrancelhas erguidas, sorriso e uma estrela sobre a cabeca','descansado':'descansado: olhos fechados suaves, sorriso calmo e um z sobre a cabeca','normal':'tranquilo','cansado':'cansado: olhos pesados, olheiras, ombros baixos, bateria fraca sobre a cabeca','estressado':'estressado: sobrancelhas tensas, boca torta, nuvem com raio e gota de suor'}
NAME={'cat':'Gatinho','dog':'Cachorro'}
items=[]
STATES={1:('normal','cansado','estressado','feliz','orgulhoso','descansado'),1.5:('normal','cansado','estressado')}
for k,res in ((1,32),(1.5,48)):
    for a in ('cat','dog'):
        for st in STATES[k]:
            sv=build(a,st,k).svg(f"Sprite pixel art {res} por {res} de {NAME[a].lower()} filhote sentado de frente, {DESC[st]}: cabeca grande, orelhas, olhos, nariz, boca, bochechas, corpo, barriga clara, patinhas, rabo, contorno marrom escuro")
            assert '#' not in sv and '"' not in sv
            items.append((res,NAME[a],st,sv))
            if k==1:
                import sys,os
                for out in sys.argv[1:]:
                    open(os.path.join(out,f"{'cat' if a=='cat' else 'dog'}-{st}.svg"),'w').write(sv.replace('%23','#'))
json.dump(items,open('items2.json','w'))
