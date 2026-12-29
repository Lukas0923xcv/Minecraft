import gzip,struct,sys,collections
def load(p):
    b=gzip.decompress(open(p,'rb').read());o=[0]
    def r(f):
        s=struct.calcsize('>'+f);v=struct.unpack_from('>'+f,b,o[0]);o[0]+=s;return v[0]
    def st():
        n=r('H');s=b[o[0]:o[0]+n].decode('utf8','replace');o[0]+=n;return s
    def pl(t):
        if t==1:return r('b')
        if t==2:return r('h')
        if t==3:return r('i')
        if t==4:return r('q')
        if t==5:return r('f')
        if t==6:return r('d')
        if t==8:return st()
        if t==7:
            n=r('i');v=b[o[0]:o[0]+n];o[0]+=n;return v
        if t in(11,12):
            n=r('i');f='>%d%s'%(n,'i' if t==11 else 'q');v=struct.unpack_from(f,b,o[0]);o[0]+=struct.calcsize(f);return v
        if t==9:
            e=r('b');n=r('i');return [pl(e) for _ in range(n)]
        if t==10:
            d={}
            while 1:
                e=r('b')
                if e==0:return d
                k=st();d[k]=pl(e)
    r('b');st();return pl(10)
def blocks(reg):
    s=reg['Size'];sx,sy,sz=abs(s['x']),abs(s['y']),abs(s['z']);pal=reg['BlockStatePalette'];ls=[x&(2**64-1) for x in reg['BlockStates']]
    bits=max(2,(len(pal)-1).bit_length());big=0
    for i in range(sx*sy*sz):
        a=i*bits;w=a>>6;q=a&63;v=ls[w]>>q
        if q+bits>64:v|=ls[w+1]<<(64-q)
        yield i%sx,i//(sx*sz),(i//sx)%sz,pal[v&((1<<bits)-1)]
def bs(p):
    pr=p.get('Properties');return p['Name']+('['+','.join(f'{k}={v}' for k,v in sorted(pr.items()))+']' if pr else '')
