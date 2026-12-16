import importlib.util, pathlib, unittest
s=importlib.util.spec_from_file_location('watch',pathlib.Path(__file__).with_name('entertainment_update_watch.py'));w=importlib.util.module_from_spec(s);s.loader.exec_module(w)
class Guards(unittest.TestCase):
 def base(self):return dict(package='org.example.app',signer='trusted',code=3,min_sdk=24,abis=['armeabi-v7a'],bytes=100)
 def test_valid_upgrade(self):
  a=self.base();b=self.base();a['code']=4;self.assertTrue(w.validate(a,b,'org.example.app',3))
 def test_reject_identity_and_signer_changes(self):
  for key,value in [('package','other.app'),('signer','other-key')]:
   a=self.base();a.update(code=4);a[key]=value
   with self.assertRaises(RuntimeError):w.validate(a,self.base(),'org.example.app',3)
 def test_reject_lost_compatibility(self):
  for key,value in [('min_sdk',30),('abis',['arm64-v8a']),('bytes',100*1024*1024)]:
   a=self.base();a.update(code=4);a[key]=value
   with self.assertRaises(RuntimeError):w.validate(a,self.base(),'org.example.app',3)
 def test_no_downgrades(self):self.assertFalse(w.validate(self.base(),self.base(),'org.example.app',4))
 def test_public_catalogue_parser_fails_closed(self):
  with self.assertRaises(RuntimeError):w.cards('<html>unavailable</html>')
  x=w.cards('<div class="w-full h-full bg-white rounded-2xl border border-gray-200"><h3 title="ClipBox 1.6.3.2">X</h3><a href="https://example.org/a.apk">Download</a></div>');self.assertEqual(x[0]['title'],'ClipBox 1.6.3.2')
 def test_splash_and_error_are_not_launch_success(self):
  self.assertFalse(w.launch_ok('app','app','app',['Logo'],0));self.assertFalse(w.launch_ok('app','app','app',['Logo','Update required','Download'],3));self.assertTrue(w.launch_ok('app','app','app',['Welcome','Login','Skip'],3))
 def test_actual_redistribution_restriction_needs_confirmation(self):
  terms=['Do not redistribute or use commercially without written permission']
  self.assertTrue(w.redistribution_blocked(terms,False));self.assertFalse(w.redistribution_blocked(terms,True));self.assertFalse(w.redistribution_blocked(['Welcome','Login'],False))
if __name__=='__main__':unittest.main()
