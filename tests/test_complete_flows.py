import unittest, time, urllib.parse
from test_local_flows import request

def login(name, password='123456'):
    _,res=request('/login/login',{'username':name,'password':password})
    return res['data']['token'],res['data']['user']

def actor(role=2):
    stamp=str(time.time_ns())
    email='regression'+stamp+'@example.com'
    _,res=request('/login/register',{'email':email,'phone':'137'+stamp[-8:],'password':'Test123456','role':role})
    assert res['code']==20,res
    return login(email,'Test123456')

class CompleteFlows(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.admin,cls.admin_user=login('admin')
        cls.owner,cls.owner_user=actor()
        cls.other,cls.other_user=actor()
        cls.singer,cls.singer_user=actor(1)
        cls.other_singer,cls.other_singer_user=actor(1)
        _,res=request('/music/Recommend')
        cls.music=res['data']['hotMusic'][0]['musicId']

    def assertDenied(self,response):
        status,res=response
        self.assertTrue(status in (401,403) or (isinstance(res,dict) and res.get('code')==50),response)

    def new_list(self):
        name='regression-'+str(time.time_ns())
        _,created=request('/songList/create',{'name':name,'message':'regression'},token=self.owner)
        self.assertEqual(created['code'],20)
        _,lists=request('/songList/getMySongList',token=self.owner)
        return next(x['id'] for x in lists['data']['list'] if x['name']==name)

    def new_music(self):
        title='regression-'+str(time.time_ns())
        _,created=request('/singer/addMusic',{'musicName':title,'musicUrl':'http://localhost/file/music/demo1.wav','imageUrl':'http://localhost/file/image/pic1.png','timelength':12,'activation':0,'tagList':['test']},token=self.singer)
        self.assertEqual(created['code'],20)
        _,res=request('/music/search?keyword='+title)
        return res['data']['list'][0]['musicId']

    def test_profile_cannot_change_role_password_or_activation(self):
        data={k:self.owner_user[k] for k in ('username','email','phone')}
        data.update(role=0,activation=1,password='plain-text',about='updated safely')
        _,result=request('/setting/setMessage',data,token=self.owner)
        self.assertEqual(result['code'],20)
        _,result=request('/login/getInfo',token=self.owner)
        self.assertEqual(result['data']['user']['role'],2)
        self.assertEqual(result['data']['user']['activation'],0)
        _,result=request('/login/login',{'username':self.owner_user['email'],'password':'Test123456'})
        self.assertEqual(result['code'],20)

    def test_empty_password_change_is_rejected(self):
        token,user=actor()
        self.assertDenied(request('/setting/setPassword?oldPassword=Test123456&newPassword=',token=token,raw=b''))
        _,result=request('/login/login',{'username':user['email'],'password':'Test123456'})
        self.assertEqual(result['code'],20)

    def test_password_change_roundtrip(self):
        token,user=actor()
        _,result=request('/setting/setPassword?oldPassword=Test123456&newPassword=Changed123',token=token,raw=b'')
        self.assertEqual(result['code'],20)
        _,result=request('/login/login',{'username':user['email'],'password':'Changed123'})
        self.assertEqual(result['code'],20)

    def test_profile_duplicate_email_is_rejected(self):
        data={k:self.owner_user[k] for k in ('username','email','phone')}
        data['email']=self.other_user['email']
        self.assertDenied(request('/setting/setMessage',data,token=self.owner))

    def test_singer_search_handles_apostrophe(self):
        status,result=request('/singer/pageMusic/1/10?keyword=%27',token=self.singer)
        self.assertEqual(status,200)
        self.assertEqual(result['code'],20)

    def test_avatar_update_roundtrip(self):
        _,result=request('/setting/setIcon?iconUrl=http%3A%2F%2Flocalhost%2Ffile%2Fimage%2Fpic1.png',token=self.other,raw=b'')
        self.assertEqual(result['code'],20)
        _,result=request('/login/getInfo',token=self.other)
        self.assertEqual(result['data']['user']['imageUrl'],'http://localhost/file/image/pic1.png')

    def test_songlist_cannot_be_modified_by_another_user(self):
        lid=self.new_list()
        try:
            self.assertDenied(request(f'/songList/addSong?songId={self.music}&listId={lid}',token=self.other,raw=b''))
        finally: request(f'/songList/removeSongList?listId={lid}',token=self.owner,raw=b'')

    def test_client_cannot_spoof_owner_id_header(self):
        lid=self.new_list()
        try:
            result=request(f'/songList/addSong?songId={self.music}&listId={lid}',token=self.other,raw=b'',extra_headers={'id':str(self.owner_user['id']),'role':'0'})
            self.assertDenied(result)
        finally: request(f'/songList/removeSongList?listId={lid}',token=self.owner,raw=b'')

    def test_songlist_cannot_be_modified_anonymously(self):
        lid=self.new_list()
        try:
            self.assertDenied(request(f'/songList/addSong?songId={self.music}&listId={lid}',raw=b''))
        finally: request(f'/songList/removeSongList?listId={lid}',token=self.owner,raw=b'')

    def test_failed_delete_preserves_other_users_songs(self):
        lid=self.new_list()
        request(f'/songList/addSong?songId={self.music}&listId={lid}',token=self.owner,raw=b'')
        try:
            self.assertDenied(request(f'/songList/removeSongList?listId={lid}',token=self.other,raw=b''))
            _,res=request(f'/songList/select?listId={lid}')
            self.assertEqual([x['musicId'] for x in res['data']['musicList']],[self.music])
        finally: request(f'/songList/removeSongList?listId={lid}',token=self.owner,raw=b'')

    def test_songlist_favorites_are_isolated_between_users(self):
        lid=self.new_list()
        try:
            request(f'/mylike/addList?listId={lid}',token=self.owner,raw=b'')
            _,first=request(f'/songList/select?listId={lid}',token=self.owner)
            self.assertEqual(first['data']['listMessage']['isLike'],1)
            _,second=request(f'/songList/select?listId={lid}',token=self.other)
            self.assertEqual(second['data']['listMessage']['isLike'],0)
            request(f'/mylike/removeList?listId={lid}',token=self.owner,raw=b'')
            _,third=request(f'/songList/select?listId={lid}',token=self.owner)
            self.assertEqual(third['data']['listMessage']['isLike'],0)
        finally: request(f'/songList/removeSongList?listId={lid}',token=self.owner,raw=b'')

    def test_songlist_search_handles_quote(self):
        status,result=request('/songList/search?keyword=%27')
        self.assertEqual(status,200)
        self.assertEqual(result['code'],20)

    def test_songlist_rejects_blank_name(self):
        self.assertDenied(request('/songList/create',{'name':'  '},token=self.owner))

    def test_songlist_without_cover_gets_local_default(self):
        lid=self.new_list()
        try:
            _,res=request(f'/songList/select?listId={lid}')
            self.assertTrue(res['data']['listMessage']['image'])
        finally: request(f'/songList/removeSongList?listId={lid}',token=self.owner,raw=b'')

    def test_singer_cannot_edit_another_singers_song(self):
        mid=self.new_music()
        try:
            self.assertDenied(request('/singer/update',{'musicId':mid,'musicName':'tampered','tagList':[]},token=self.other_singer))
        finally: request(f'/singer/delete?musicId={mid}',token=self.singer,raw=b'')

    def test_client_cannot_spoof_singer_id_header(self):
        mid=self.new_music()
        try:
            result=request('/singer/update',{'musicId':mid,'musicName':'tampered','tagList':[]},token=self.other_singer,extra_headers={'id':str(self.singer_user['id'])})
            self.assertDenied(result)
        finally: request(f'/singer/delete?musicId={mid}',token=self.singer,raw=b'')

    def test_singer_cannot_delete_another_singers_song(self):
        mid=self.new_music()
        try:
            self.assertDenied(request(f'/singer/delete?musicId={mid}',token=self.other_singer,raw=b''))
        finally: request(f'/singer/delete?musicId={mid}',token=self.singer,raw=b'')

    def test_listener_cannot_publish_messages(self):
        self.assertDenied(request('/msg/addMsg?title=test&message=test&towhose='+str(self.owner_user['id']),token=self.other,raw=b''))

    def test_group_messages_start_unread_and_mark_read(self):
        request('/msg/readMsg',token=self.other,raw=b'')
        _,res=request('/msg/addMsg?title=regression&message=hello&togroup=role2',token=self.admin,raw=b'')
        self.assertEqual(res['code'],20)
        _,res=request('/msg/getCount',token=self.other)
        self.assertEqual(res['data']['unReadMsg'],1)
        request('/msg/readMsg',token=self.other,raw=b'')
        _,res=request('/msg/getCount',token=self.other)
        self.assertEqual(res['data']['unReadMsg'],0)

    def test_direct_message_and_list(self):
        title='direct-'+str(time.time_ns())
        _,res=request('/msg/addMsg?'+urllib.parse.urlencode({'title':title,'message':'hello','towhose':self.other_user['id']}),token=self.admin,raw=b'')
        self.assertEqual(res['code'],20)
        _,res=request('/msg/getMsg',token=self.other)
        self.assertIn(title,[x['title'] for x in res['data']['msg']])

    def test_invalid_message_recipient_is_business_error(self):
        status,res=request('/msg/addMsg?title=test&message=test&towhose=1.2',token=self.admin,raw=b'')
        self.assertEqual(status,200)
        self.assertEqual(res['code'],50)

    def test_admin_search_handles_quote(self):
        status,res=request('/admin/pageMusic/1/10?keyword=%27',token=self.admin)
        self.assertEqual(status,200)
        self.assertEqual(res['code'],20)

    def test_listener_cannot_access_admin(self):
        self.assertDenied(request('/admin/pageUser/1/10?keyword=',token=self.other))

    def test_public_singer_profiles_hide_password(self):
        _,res=request('/music/getRecommendSinger')
        for user in res['data']['list']: self.assertIsNone(user.get('password'))
        _,res=request('/music/singerDetails?id='+str(self.singer_user['id']))
        self.assertIsNone(res['data']['singer'].get('password'))

    def test_admin_user_listing_hides_password(self):
        _,res=request('/admin/pageUser/1/100?keyword='+urllib.parse.quote('regression'),token=self.admin)
        for user in res['data']['page']['records']: self.assertIsNone(user.get('password'))

    def test_frozen_song_is_absent_from_singer_public_list(self):
        mid=self.new_music()
        try:
            request(f'/admin/freezeMusic?id={mid}',token=self.admin,raw=b'')
            _,res=request('/music/singerDetails?id='+str(self.singer_user['id']))
            self.assertNotIn(mid,[x['musicId'] for x in res['data']['list']])
        finally: request(f'/singer/delete?musicId={mid}',token=self.singer,raw=b'')

    def test_unfreezing_singer_does_not_unfreeze_individually_frozen_songs(self):
        token,user=actor(1)
        song_a='freeze-owner-'+str(time.time_ns())
        song_b='freeze-track-'+str(time.time_ns())
        created=[]
        for title in (song_a,song_b):
            _,res=request('/singer/addMusic',{'musicName':title,'musicUrl':'http://localhost/file/music/demo1.wav','imageUrl':'http://localhost/file/image/pic1.png','timelength':12,'activation':0,'tagList':['test']},token=token)
            self.assertEqual(res['code'],20)
            _,found=request('/music/search?keyword='+title)
            created.append(found['data']['list'][0]['musicId'])
        try:
            request('/admin/freezeMusic?id='+str(created[1]),token=self.admin,raw=b'')
            request('/admin/freezeUser?id='+str(user['id']),token=self.admin,raw=b'')
            _,login_result=request('/login/login',{'username':user['email'],'password':'Test123456'})
            self.assertEqual(login_result['code'],50)
            request('/admin/unfreezeUser?id='+str(user['id']),token=self.admin,raw=b'')
            _,login_result=request('/login/login',{'username':user['email'],'password':'Test123456'})
            self.assertEqual(login_result['code'],20)
            _,visible=request('/music/search?keyword='+song_a)
            visible_ids=[music['musicId'] for music in visible['data']['list']]
            self.assertIn(created[0],visible_ids)
            _,hidden=request('/music/search?keyword='+song_b)
            self.assertNotIn(created[1],[music['musicId'] for music in hidden['data']['list']])
        finally:
            for music_id in created: request(f'/singer/delete?musicId={music_id}',token=token,raw=b'')

if __name__=='__main__': unittest.main(verbosity=2)
