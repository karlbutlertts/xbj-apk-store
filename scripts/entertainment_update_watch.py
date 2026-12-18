#!/usr/bin/env python3
"""Local LinkDrop staging -> explicit-IP device test -> validated Git publication."""
import argparse, datetime as dt, hashlib, html, ipaddress, json, os, pathlib, re
import shutil, socket, subprocess, sys, tempfile, time, urllib.parse, urllib.request, zipfile, fcntl
import xml.etree.ElementTree as ET

P = pathlib.Path
SDK = P('/Users/karlsmidlifecrisis/Library/Android/sdk')
JAVA = '/Users/karlsmidlifecrisis/Documents/Codex/2026-10-04/ok/work/remote-updater/jdk17/jdk-17.0.20.1+1/Contents/Home'
CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome'
DEFAULT_STATE = P.home()/'ProjectorGuyApp/work/entertainment-update-watch'
SOURCE = 'https://linkdrop.store/browse/firestick'
ALIASES = {'org.clipbox.player':['ClipBox'], 'com.rmedia.rplayer':['Reezn'],
 'app.netmirror.newtv':['NetMirrorTV','NetMirror TV'], 'com.amhkor.voltratv':['Voltra TV'],
 'app.aksports.live':['AK47 Sports'], 'com.community.mbox.tv':['MovieBox','Movie Box'],
 'topic.election.sector':['HD Streamz'], 'com.vyse.vyse_tv':['VyseTV','Vyse TV','Streaming Services'],
 'com.linkdrop.tvapp':['LinkDrop']}

def entertainment_folder(entry):
 tags=entry.get('tags',[])
 category=next((t for t in ['sports','livetv','movies','streaming','tools'] if t in tags),'tools')
 return P('entertainment')/category

def now(): return dt.datetime.now(dt.timezone.utc).isoformat()
def clean(s): return re.sub(r'(https?://)[^/@\s]+@',r'\1[redacted]@',s)
def run(args, timeout=60, binary=False, check=True):
 env=os.environ.copy(); env['JAVA_HOME']=JAVA
 env['PATH']=str(STATE/'tools/bin')+os.pathsep+env.get('PATH','')
 r=subprocess.run([str(a) for a in args],capture_output=True,timeout=timeout,env=env)
 if check and r.returncode: raise RuntimeError(clean((r.stderr+r.stdout).decode(errors='replace'))[-1500:])
 return r.stdout if binary else r.stdout.decode(errors='replace')
def load(): return json.loads((STATE/'state.json').read_text()) if (STATE/'state.json').exists() else {'candidates':{},'seen':{}}
def save(s):
 STATE.mkdir(parents=True,exist_ok=True); q=STATE/'state.tmp';q.write_text(json.dumps(s,indent=2));q.replace(STATE/'state.json')
def sha(p):
 h=hashlib.sha256()
 with open(p,'rb') as f:
  for b in iter(lambda:f.read(1024*1024),b''):h.update(b)
 return h.hexdigest()
def entries(): return [x for x in json.loads((REPO/'apps.json').read_text()) if x.get('file','').startswith('entertainment/')]
def cards(dom):
 result=[]
 for chunk in dom.split('<div class="w-full h-full bg-white rounded-2xl border border-gray-200')[1:]:
  m=re.search(r'<h3[^>]+title="([^"]+)"',chunk)
  if not m:continue
  for href in re.findall(r'<a\b[^>]*href="([^"]+)"',chunk):
   href=html.unescape(href); u=urllib.parse.urlsplit(href)
   if href.startswith('/api/dl?') or (u.scheme=='https' and u.path.lower().endswith('.apk')):
    result.append({'title':html.unescape(m.group(1)),'url':urllib.parse.urljoin(SOURCE,href)});break
 if not result:raise RuntimeError('Public catalogue format changed or did not load; nothing will be published')
 return result
def catalogue():
 with tempfile.TemporaryDirectory(prefix='pg-linkdrop-browser-') as profile:
  dom=run([CHROME,'--headless=new','--disable-gpu','--no-first-run','--disable-background-networking',
   '--user-data-dir='+profile,'--virtual-time-budget=12000','--dump-dom',SOURCE],timeout=50)
  if len(dom)>8*1024*1024:raise RuntimeError('Unexpected catalogue size')
  return cards(dom)
def metadata(apk):
 with zipfile.ZipFile(apk) as z:
  if len(z.infolist())>50000 or sum(i.file_size for i in z.infolist())>512*1024*1024:raise RuntimeError('Unexpected APK archive size')
  if 'AndroidManifest.xml' not in z.namelist() or 'classes.dex' not in z.namelist() or z.testzip():raise RuntimeError('Not a complete single APK')
 bad=run([SDK/'build-tools/35.0.0/aapt','dump','badging',apk]);m=re.search(r"package: name='([^']+)' versionCode='(\d+)' versionName='([^']*)'",bad)
 if not m or re.search(r"package:.* split='",bad):raise RuntimeError('Missing APK identity or split APK')
 sig=run([SDK/'build-tools/35.0.0/apksigner','verify','--print-certs',apk]);cert=re.search(r'certificate SHA-256 digest: ([a-f0-9]{64})',sig)
 if not cert:raise RuntimeError('APK signature could not be verified')
 sdk=re.search(r"sdkVersion:'(\d+)'",bad);abis=re.search(r'native-code: (.*)',bad)
 return {'package':m[1],'code':int(m[2]),'version':m[3],'min_sdk':int(sdk[1]) if sdk else 1,
  'abis':re.findall(r"'([^']+)'",abis[1]) if abis else [],'signer':cert[1],'sha256':sha(apk),'bytes':P(apk).stat().st_size}
def validate(candidate, baseline, package, current_code):
 if candidate['package']!=package or baseline['package']!=package:raise RuntimeError('Package mismatch')
 if candidate['signer']!=baseline['signer']:raise RuntimeError('Signing certificate changed')
 if candidate['code']<=current_code:return False
 if candidate['min_sdk']>baseline['min_sdk']:raise RuntimeError('Minimum Android version increased; hold for model review')
 if candidate['abis'] and not any(a in candidate['abis'] for a in ['armeabi-v7a','armeabi']):raise RuntimeError('No ARMv7 support')
 if candidate['bytes']>=95*1024*1024:raise RuntimeError('APK exceeds the repository plain-file limit')
 return True
def download(url, dest):
 req=urllib.request.Request(url,headers={'User-Agent':'ProjectorGuyUpdateWatch/1.0'})
 with urllib.request.urlopen(req,timeout=30) as r,open(dest,'wb') as f:
  if urllib.parse.urlsplit(r.url).scheme!='https':raise RuntimeError('Non-HTTPS download redirect')
  count=0
  while True:
   b=r.read(128*1024)
   if not b:break
   count+=len(b)
   if count>95*1024*1024:raise RuntimeError('Download too large')
   f.write(b)
def source_id(card):
 u=urllib.parse.urlsplit(card['url']);q=urllib.parse.parse_qs(u.query)
 return card['title']+'|'+(q.get('u',[urllib.parse.urlunsplit((u.scheme,u.netloc,u.path,'',''))])[0])
def scan(limit, dom_file=None):
 run(['git','-C',REPO,'fetch','origin','main'])
 run(['git','-C',REPO,'merge','--ff-only','origin/main'])
 s=load(); listing=cards(P(dom_file).read_text()) if dom_file else catalogue(); count=0; notes=[]
 for entry in sorted(entries(),key=lambda x:0 if x['packageName'] in ['org.clipbox.player','com.rmedia.rplayer'] else 1):
  pkg=entry['packageName']; aliases=ALIASES.get(pkg,[])
  matches=[c for c in listing if any(re.match(re.escape(a)+r'(?:\s|\d|$)',c['title'],re.I) for a in aliases)]
  if not matches:continue
  card=matches[0];identity=source_id(card);seen=s['seen'].get(pkg,{})
  if seen.get('identity')==identity and time.time()-seen.get('time',0)<7*86400:continue
  if count>=limit:break
  count+=1;folder=STATE/'staged'/pkg;folder.mkdir(parents=True,exist_ok=True);tmp=folder/'candidate.part'
  try:
   download(card['url'],tmp);meta=metadata(tmp);base=metadata(REPO/'apks'/entry['file'])
   if validate(meta,base,pkg,int(entry['versionCode'])):
    ident=pkg+':'+meta['sha256'];dest=folder/(str(meta['code'])+'-'+meta['sha256'][:12]+'.apk');tmp.replace(dest)
    if ident not in s['candidates']:
     s['candidates'][ident]={'id':ident,'package':pkg,'name':entry['name'],'source':'LinkDrop public catalogue',
      'source_title':card['title'],'apk':str(dest),'meta':meta,'baseline_sha256':base['sha256'],
      'baseline_file':entry['file'],'status':'staged','discovered_at':now()};notes.append(entry['name']+' '+meta['version']+' staged; ask for current test-unit IP')
   else:tmp.unlink(missing_ok=True)
   s['seen'][pkg]={'identity':identity,'time':time.time()}
  except Exception as e:
   tmp.unlink(missing_ok=True);notes.append(entry['name']+' held: '+clean(str(e)));s['seen'][pkg]={'identity':identity,'time':time.time(),'error':clean(str(e))}
  save(s)
 save(s);print(json.dumps({'notes':notes,'staged':[{'id':k,'name':v['name'],'version':v['meta']['version']} for k,v in s['candidates'].items() if v['status']=='staged']},indent=2))
def adb(serial,*args,timeout=30,binary=False,check=True):return run([SDK/'platform-tools/adb','-s',serial,*args],timeout,binary,check)
def foreground(serial):
 s=adb(serial,'shell','dumpsys','activity','activities');rows=[l for l in s.splitlines() if 'topResumedActivity' in l]
 return '\n'.join(rows)
def launch_ok(pkg, fg1, fg2, texts, interactive):
 if pkg not in fg1 or pkg not in fg2:return False
 blocked=['update required','something went wrong','unable to connect','device is not supported','keeps stopping']
 return len(texts)>=3 and interactive>=2 and not any(x in ' '.join(texts).lower() for x in blocked)
def redistribution_blocked(texts, confirmed):
 text=' '.join(texts).lower()
 return not confirmed and 'do not redistribute' in text and 'written permission' in text
def test(device, packages):
 ip=ipaddress.ip_address(device)
 if ip.version!=4 or not any(ip in ipaddress.ip_network(x) for x in ['192.168.0.0/16','10.0.0.0/8','172.16.0.0/12']):raise RuntimeError('Supply the current projector LAN IPv4 address')
 with socket.create_connection((device,5555),3):pass
 serial=device+':5555';run([SDK/'platform-tools/adb','connect',serial],timeout=12)
 if adb(serial,'get-state').strip()!='device':raise RuntimeError('Approve Android debugging on this test unit')
 api=int(adb(serial,'shell','getprop','ro.build.version.sdk').strip());model=adb(serial,'shell','getprop','ro.product.device').strip();s=load()
 for key,c in s['candidates'].items():
  if c['status']!='staged' or (packages and c['package'] not in packages):continue
  pkg=c['package'];proof=STATE/'evidence'/(pkg+'-'+str(c['meta']['code']));proof.mkdir(parents=True,exist_ok=True)
  try:
   if sha(c['apk'])!=c['meta']['sha256']:raise RuntimeError('Staged APK changed')
   if c['meta']['min_sdk']>api:raise RuntimeError('Test unit Android is too old')
   installed=adb(serial,'shell','pm','path',pkg,check=False).splitlines()
   if len([x for x in installed if x.startswith('package:')])>1:raise RuntimeError('Installed split package requires review; no uninstall attempted')
   result=adb(serial,'install','-r',c['apk'],timeout=150)
   if 'Success' not in result:raise RuntimeError('Install failed: '+result[-500:])
   component=''
   for cat in ['android.intent.category.LEANBACK_LAUNCHER','android.intent.category.LAUNCHER']:
    resolved=adb(serial,'shell','cmd','package','resolve-activity','--brief','-a','android.intent.action.MAIN','-c',cat,pkg).strip().splitlines()
    if resolved and resolved[-1].startswith(pkg+'/'):component=resolved[-1];break
   if not component:raise RuntimeError('No TV or Android launch activity')
   adb(serial,'shell','am','start','-W','-n',component);time.sleep(6);fg1=foreground(serial);time.sleep(6);fg2=foreground(serial)
   remote='/sdcard/pg-update-proof.xml';adb(serial,'shell','rm','-f',remote);dump=adb(serial,'shell','uiautomator','dump',remote,timeout=15)
   if 'dumped to' not in dump:raise RuntimeError('UI could not be inspected; manual review required')
   xml=adb(serial,'shell','cat',remote);root=ET.fromstring(xml);nodes=list(root.iter('node'))
   if not any(n.get('package')==pkg for n in nodes):raise RuntimeError('UI hierarchy does not belong to candidate; manual review required')
   texts=list(dict.fromkeys(n.get('text') or n.get('content-desc') for n in nodes if n.get('text') or n.get('content-desc')))
   interactive=sum(n.get('clickable')=='true' and n.get('enabled')=='true' for n in nodes)
   (proof/'screen.png').write_bytes(adb(serial,'exec-out','screencap','-p',binary=True));(proof/'ui.xml').write_text(xml)
   if not launch_ok(pkg,fg1,fg2,texts,interactive):raise RuntimeError('Launch/UI gate failed; no publication')
   c.update(status='passed',tested_at=now(),test={'device':model,'api':api,'install':'passed','launch':'passed','playback':'not verified','sha256':c['meta']['sha256']})
   if redistribution_blocked(texts,pkg in s.get('redistribution_permissions',{})):
    c.update(status='held-publisher-permission',error='App terms require written redistribution permission; await Karl confirmation')
   print(c['name']+' '+c['meta']['version']+': install and launch passed; '+c['status'],flush=True)
  except Exception as e:c.update(status='held',error=clean(str(e)));print(c['name']+' held: '+clean(str(e)),flush=True)
  finally:
   adb(serial,'shell','input','keyevent','3',check=False);save(s);time.sleep(6)
def verify_public(c):
 url='https://raw.githubusercontent.com/karlbutlertts/xbj-apk-store/'+c['commit']+'/'+urllib.parse.quote(c['public_file'])
 h=hashlib.sha256()
 with urllib.request.urlopen(url,timeout=30) as r:
  for data in iter(lambda:r.read(1024*1024),b''):h.update(data)
 if h.hexdigest()!=c['meta']['sha256']:raise RuntimeError('Published APK download hash mismatch')
 c.update(status='published',published_at=now())
def publish():
 s=load()
 for c in s['candidates'].values():
  if c['status']=='published-pending-verification':verify_public(c);save(s)
 passed=[c for c in s['candidates'].values() if c['status']=='passed']
 if not passed:print('No passing candidates to publish');return
 run(['git','-C',REPO,'fetch','origin','main'])
 run(['git','-C',REPO,'merge','--ff-only','origin/main'])
 allapps=json.loads((REPO/'apps.json').read_text()); paths=[]; published=[]
 for c in passed:
  entry=next(x for x in allapps if x.get('packageName')==c['package'] and x.get('file','').startswith('entertainment/'))
  base=metadata(REPO/'apks'/entry['file'])
  if not validate(c['meta'],base,c['package'],int(entry['versionCode'])):c['status']='superseded';continue
  if c['test']['sha256']!=sha(c['apk']):raise RuntimeError('Tested bytes changed')
  filename=re.sub(r'[^A-Za-z0-9_.-]','-',c['name'])+'-'+re.sub(r'[^A-Za-z0-9_.-]','-',c['meta']['version'])+'-vc'+str(c['meta']['code'])+'.apk'
  relative=str(entertainment_folder(entry)/filename);repo_file='apks/'+relative;target=REPO/repo_file
  target.parent.mkdir(parents=True,exist_ok=True)
  if target.exists() and sha(target)!=c['meta']['sha256']:raise RuntimeError('Immutable APK filename collision')
  shutil.copy2(c['apk'],target);entry.update(file=relative,versionCode=c['meta']['code'],versionName=c['meta']['version'],sha256=c['meta']['sha256'],size=str(round(c['meta']['bytes']/1048576))+' MB',updated=dt.datetime.now().strftime('%B %Y'),updatedAt=now())
  evidence=P('validation/entertainment')/(c['package']+'-'+str(c['meta']['code'])+'.json');(REPO/evidence).parent.mkdir(parents=True,exist_ok=True)
  (REPO/evidence).write_text(json.dumps({'package':c['package'],'versionCode':c['meta']['code'],'versionName':c['meta']['version'],'sha256':c['meta']['sha256'],'signer_sha256':c['meta']['signer'],'minSdk':c['meta']['min_sdk'],'abis':c['meta']['abis'],'test':c['test'],'testedAt':c['tested_at']},indent=2)+'\n');paths.extend([repo_file,str(evidence)]);published.append((c,repo_file))
 if not published:save(s);print('Candidates already superseded');return
 (REPO/'apps.json').write_text(json.dumps(allapps,indent=2,ensure_ascii=False)+'\n');paths.append('apps.json')
 # Only the updater's known source files and the exact validated release files are staged.
 for f in ['scripts/entertainment_update_watch.py','scripts/test_entertainment_update_watch.py','docs/ENTERTAINMENT_UPDATE_WATCH.md']:
  if (REPO/f).exists():paths.append(f)
 run(['git','-C',REPO,'add','--',*paths]);staged=run(['git','-C',REPO,'diff','--cached','--name-only']).splitlines()
 if not set(staged).issubset(set(paths)) or 'apps.json' not in staged:raise RuntimeError('Unrelated staged changes or missing catalogue detected; nothing pushed')
 run(['git','-C',REPO,'commit','-m','Publish validated Entertainment app updates and local update watcher'])
 commit=run(['git','-C',REPO,'rev-parse','HEAD']).strip();run(['git','-C',REPO,'push','origin','HEAD:main'],timeout=180)
 for c,relative in published:c.update(status='published-pending-verification',commit=commit,public_file=relative)
 save(s)
 for c,relative in published:verify_public(c);save(s)
 save(s);print(json.dumps({'commit':commit,'published':[c['name']+' '+c['meta']['version'] for c,_ in published]},indent=2))

def main():
 global REPO,STATE,LOCK
 parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--repo',type=P,default=P(__file__).resolve().parents[1]);parser.add_argument('--state',type=P,default=DEFAULT_STATE)
 sub=parser.add_subparsers(dest='command',required=True);p=sub.add_parser('scan');p.add_argument('--limit',type=int,default=2);p.add_argument('--dom-file');p=sub.add_parser('test');p.add_argument('--device',required=True,help='Current batch IP, always explicitly supplied; no remembered default');p.add_argument('--package',action='append',default=[]);sub.add_parser('publish');sub.add_parser('status')
 args=parser.parse_args();REPO=args.repo.resolve();STATE=args.state.resolve();STATE.mkdir(parents=True,exist_ok=True)
 LOCK=open(STATE/'run.lock','w');fcntl.flock(LOCK,fcntl.LOCK_EX|fcntl.LOCK_NB)
 if args.command=='scan':scan(args.limit,args.dom_file)
 elif args.command=='test':test(args.device,args.package)
 elif args.command=='publish':publish()
 else:print(json.dumps([{k:v for k,v in c.items() if k not in ['apk','test']} for c in load()['candidates'].values()],indent=2))
if __name__=='__main__':
 try:main()
 except Exception as error:print(clean(str(error)),file=sys.stderr);sys.exit(1)
