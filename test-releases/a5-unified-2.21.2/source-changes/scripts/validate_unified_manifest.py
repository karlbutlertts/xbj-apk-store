from pathlib import Path
import xml.etree.ElementTree as E
r=Path(__file__).resolve().parents[1];tree=E.parse(r/'app/src/main/AndroidManifest.xml');ns='{http://schemas.android.com/apk/res/android}';permissions={n.get(ns+'name') for n in tree.getroot().findall('uses-permission')}
required={'android.permission.INTERNET','android.permission.FOREGROUND_SERVICE','android.permission.FOREGROUND_SERVICE_SPECIAL_USE','android.permission.POST_NOTIFICATIONS','android.permission.WRITE_SECURE_SETTINGS','android.permission.RECEIVE_BOOT_COMPLETED'}
assert required<=permissions,required-permissions
app=tree.getroot().find('application');services={(('com.projectorguy.app'+n.get(ns+'name')) if n.get(ns+'name','').startswith('.') else n.get(ns+'name')):n for n in app.findall('service')}
for name in ['com.projectorguy.app.HelperRepairService','com.projectorguy.phoneremote.RemoteService']:
 assert name in services,name
 assert services[name].get(ns+'foregroundServiceType')=='specialUse',name
 assert services[name].get(ns+'exported')=='false',name
for name in ['com.projectorguy.app.KeystoneEnglishService','com.projectorguy.app.ItvxSelectionService','com.projectorguy.phoneremote.PointerService']:
 assert services[name].get(ns+'permission')=='android.permission.BIND_ACCESSIBILITY_SERVICE',name
print('Unified manifest: required permissions and service declarations pass')
