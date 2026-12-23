#!/usr/bin/env python3
"""WIP: starts every /loadtest scenario with a small count on a local server and prints what it says.

    python scripts/try_loadtests.py      (after: python scripts/build.py --tag dev; needs JDK 25)
"""
import os,sys,zipfile,time,pathlib,tempfile
ROOT=pathlib.Path(__file__).resolve().parent.parent
sys.path.insert(0,str(ROOT/'scripts'))
import smoke_test as st
d=pathlib.Path(tempfile.mkdtemp(prefix='mc-lt-'))/'server'
zipfile.ZipFile(ROOT/'dist/minecraft-server-26.3-dev.zip').extractall(d)
(d/'eula.txt').write_text('eula=true\n')
st.set_property(d/'server.properties','server-port',str(st.free_port()))
st.prefetch_vanilla(d)
s=st.Server([os.environ.get('JAVA_BIN','java')]+st.jvm_flags('4G')+['-jar','server.jar','--nogui'],d,d.parent/'console.log')
print('done',bool(s.wait_for(r'Done \(',300)),d)
for sc,mx,wait in (('hoppers',160,25),('redstone',50,25),('items',500,25),('drops',200,30),('villagers',40,40),('players',5,40)):
    m=len(s.lines); s.send(f'execute positioned 0 0 0 run loadtest {sc} 10 {mx}')
    s.wait_for(r'Checking if|ended early|Incorrect|in the way',wait+40,m); time.sleep(9)
    s.send('loadtest stop'); time.sleep(2)
    print('\n'.join(l[:230] for l in s.lines[m:] if 'logged in' not in l and 'lost conn' not in l)[:2500])
m=len(s.lines); s.send('loadtest results'); s.command('execute if entity @e[tag=perfdash_loadtest]','Test',10); s.command('fill -16 150 -16 31 160 31 stone replace glass','filled',20)
s.send('stop'); s.proc.wait(120); print('\n'.join(s.lines[m:])[-2500:])
print(st.analyse(d,s.lines)); print((d/'usercache.json').read_text() if (d/'usercache.json').exists() else 'no usercache', list((d/'world').rglob('*playerdata*')), (d/'world/perfdash-loadtest.properties').exists())
