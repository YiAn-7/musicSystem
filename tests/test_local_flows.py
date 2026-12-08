import json, unittest, urllib.request, urllib.error, urllib.parse, time
from pathlib import Path

BASE='http://localhost'
def request(path, data=None, token=None, raw=None, content_type=None, extra_headers=None):
    headers={}
    if token: headers['Authorization']=token
    if extra_headers: headers.update(extra_headers)
    if data is not None:
        raw=json.dumps(data).encode(); content_type='application/json'
    if content_type: headers['Content-Type']=content_type
    req=urllib.request.Request(BASE+path,data=raw,headers=headers)
    try:
        with urllib.request.urlopen(req,timeout=15) as res:
            body=res.read(); status=res.status
    except urllib.error.HTTPError as e:
        body=e.read(); status=e.code
    try: body=json.loads(body)
    except (ValueError,UnicodeDecodeError): pass
    return status,body

class LocalFlows(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        _, result=request('/login/login',{'username':'demo_user','password':'123456'})
        cls.token=result['data']['token']

    def test_profile_never_returns_password(self):
        status,result=request('/login/getInfo',token=self.token)
        self.assertEqual(status,200)
        self.assertIsNone(result['data']['user'].get('password'))

    def test_favorite_users_recommendations_are_isolated(self):
        _,rec=request('/music/Recommend')
        first=rec['data']['hotMusic'][0]['musicId']
        request('/mylike/add?musicId='+str(first),token=self.token,raw=b'')
        try:
            stamp=str(time.time_ns())
            email='second'+stamp+'@example.com'
            _,other=request('/login/register',{'email':email,'phone':'139'+stamp[-8:],'password':'123456','role':2})
            self.assertEqual(other['code'],20)
            _,other=request('/login/login',{'username':email,'password':'123456'})
            status,result=request('/mylike/getMyLike',token=other['data']['token'])
            self.assertEqual(status,200)
            self.assertNotIn(first,[x['musicId'] for x in result['data']['likeList']])
        finally:
            request('/mylike/remove?musicId='+str(first),token=self.token,raw=b'')

    def test_file_hosted_avatar_survives_profile_reload(self):
        _,user=request('/login/login',{'username':'demo_user','password':'123456'})
        token=user['data']['token']; uid=user['data']['user']['id']
        _,res=request('/setting/setIcon?iconUrl=http%3A%2F%2Flocalhost%2Ffile%2Fimage%2Fpic1.png',token=token,raw=b'')
        self.assertEqual(res['code'],20)
        _,res=request('/login/getInfo',token=token)
        self.assertEqual(res['data']['user']['imageUrl'],'http://localhost/file/image/pic1.png')

    def test_search_accepts_apostrophe_as_plain_text(self):
        status,result=request('/music/search?keyword=%27')
        self.assertEqual(status,200)
        self.assertEqual(result['code'],20)
        self.assertEqual(result['data']['list'],[])

    def test_expired_or_malformed_token_is_rejected_cleanly(self):
        status,_=request('/setting/setIcon?iconUrl=test',token='invalid-token',raw=b'')
        self.assertEqual(status,401)

    def test_upload_without_extension_has_business_error(self):
        body=b'--test\r\nContent-Disposition: form-data; name="file"; filename="README"\r\nContent-Type: text/plain\r\n\r\nhello\r\n--test--\r\n'
        status,result=request('/upload/upImage',raw=body,content_type='multipart/form-data; boundary=test')
        self.assertEqual(status,200)
        self.assertEqual(result['code'],50)

    def test_local_registration_can_login_without_email_server(self):
        stamp=str(time.time_ns())
        email='local'+stamp+'@example.com'
        _, result=request('/login/register',{'email':email,'phone':'139'+stamp[-8:],'password':'Test123456','role':2})
        self.assertEqual(result['code'],20)
        _,result=request('/login/login',{'username':email,'password':'Test123456'})
        self.assertEqual(result['code'],20,result.get('message'))

    def test_favorite_add_list_remove(self):
        _,recommend=request('/music/Recommend')
        music= recommend['data']['hotMusic'][0]['musicId']
        _,added=request('/mylike/add?musicId='+str(music),token=self.token,raw=b'')
        self.assertEqual(added['code'],20)
        _,likes=request('/mylike/getMyLike',token=self.token)
        self.assertIn(music,[x['musicId'] for x in likes['data']['likeList']])
        _,removed=request('/mylike/remove?musicId='+str(music),token=self.token,raw=b'')
        self.assertEqual(removed['code'],20)

    def test_songlist_create_add_remove(self):
        name='smoke-'+str(time.time_ns())
        _,result=request('/songList/create',{'name':name,'image':'http://localhost/file/image/pic1.png','message':'local smoke test','tags':'test'},token=self.token)
        self.assertEqual(result['code'],20)
        _,lists=request('/songList/getMySongList',token=self.token)
        list_id=next(x['id'] for x in lists['data']['list'] if x['name']==name)
        _,recommend=request('/music/Recommend')
        music=recommend['data']['hotMusic'][0]['musicId']
        _,result=request(f'/songList/addSong?songId={music}&listId={list_id}',token=self.token,raw=b'')
        self.assertEqual(result['code'],20)
        _,detail=request('/songList/select?listId='+str(list_id),token=self.token)
        self.assertIn(music,[x['musicId'] for x in detail['data']['musicList']])
        _,result=request(f'/songList/removeSong?songId={music}&listId={list_id}',token=self.token,raw=b'')
        self.assertEqual(result['code'],20)
        _,result=request('/songList/removeSongList?listId='+str(list_id),token=self.token,raw=b'')
        self.assertEqual(result['code'],20)

    def test_media_supports_partial_content(self):
        req=urllib.request.Request(BASE+'/file/music/demo1.wav',headers={'Range':'bytes=0-99'})
        with urllib.request.urlopen(req,timeout=15) as result:
            self.assertEqual(result.status,206)
            self.assertEqual(len(result.read()),100)

    def test_wav_upload_reports_correct_duration(self):
        audio=Path('D:/musicSystem/.runtime/media/music/demo1.wav').read_bytes()
        body=b'--test\r\nContent-Disposition: form-data; name="file"; filename="demo.wav"\r\nContent-Type: audio/wav\r\n\r\n'+audio+b'\r\n--test--\r\n'
        status,result=request('/upload/upMusic',raw=body,content_type='multipart/form-data; boundary=test')
        self.assertEqual(status,200)
        self.assertEqual(result['code'],20)
        self.assertEqual(result['data']['timelength'],12)
        self.assertTrue(result['data']['url'].startswith('http://localhost/file/music/'))

    def test_published_song_can_be_frozen_immediately(self):
        _,singer=request('/login/login',{'username':'demo_singer','password':'123456'})
        singer=singer['data']['token']
        _,admin=request('/login/login',{'username':'admin','password':'123456'})
        admin=admin['data']['token']
        title='publish-'+str(time.time_ns())
        _,created=request('/singer/addMusic',{'musicName':title,'musicUrl':'http://localhost/file/music/demo1.wav','imageUrl':'http://localhost/file/image/pic1.png','timelength':12,'activation':0,'tagList':['test'],'lyric':'http://localhost/file/lyric/demo1.lrc'},token=singer)
        self.assertEqual(created['code'],20)
        _,found=request('/music/search?keyword='+title)
        music=found['data']['list'][0]['musicId']
        try:
            _,detail=request('/music/detail?musicId='+str(music))
            self.assertEqual(detail['code'],20)
            _,frozen=request('/admin/freezeMusic?id='+str(music),token=admin,raw=b'')
            self.assertEqual(frozen['code'],20)
            _,detail=request('/music/detail?musicId='+str(music))
            self.assertEqual(detail['code'],50)
        finally:
            request('/singer/delete?musicId='+str(music),token=singer,raw=b'')

if __name__=='__main__': unittest.main(verbosity=2)
