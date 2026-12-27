import gzip,struct,sys
def load(p):
    d=gzip.open(p).read();o=[0]
    def u(f):
        s=struct.calcsize('>'+f);r=struct.unpack_from('>'+f,d,o[0])[0];o[0]+=s;return r
    def st():
        n=u('H');r=d[o[0]:o[0]+n].decode('utf8','replace');o[0]+=n;return r
    def v(t):
        if t==1:return u('b')
        if t==2:return u('h')
        if t==3:return u('i')
        if t==4:return u('q')
        if t==5:return u('f')
        if t==6:return u('d')
        if t==7:return [u('b') for _ in range(u('i'))]
        if t==8:return st()
        if t==9:
            k=u('b');return [v(k) for _ in range(u('i'))]
        if t==10:
            r={}
            while True:
                k=u('b')
                if k==0:return r
                n=st();r[n]=v(k)
        if t==11:return [u('i') for _ in range(u('i'))]
        if t==12:return [u('q') for _ in range(u('i'))]
    u('b');st();return v(10)
def blocks(R):
    s=R['Size'];sx,sy,sz=[abs(s[k]) for k in'xyz'];pal=R['BlockStatePalette'];b=max(2,(len(pal)-1).bit_length())
    big=0
    for i,l in enumerate(R['BlockStates']):big|=(l&(2**64-1))<<(64*i)
    A={}
    for i in range(sx*sy*sz):
        A[i%sx,i//(sx*sz),i//sx%sz]=pal[(big>>(i*b))&((1<<b)-1)]
    return (sx,sy,sz),A
def name(p):
    if isinstance(p,str):return p.replace('minecraft:','')
    q=p.get('Properties');return p['Name'].replace('minecraft:','')+('['+','.join(f'{k}={w}' for k,w in q.items())+']' if q else '')
