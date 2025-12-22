package com.youthcareerguide.core.data.firebase

import android.content.Context
import android.util.Log
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.FirebaseApp
import com.google.firebase.ktx.Firebase
import com.google.firebase.firestore.ktx.firestore
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class UniversityImportTest {

    @Test
    fun runImport() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Initialize Firebase (safe if already initialized)
        try { FirebaseApp.initializeApp(context) ?: FirebaseApp.getInstance() } catch (_: Exception) {}

        val firestore = Firebase.firestore
        val repo = FirebaseUniversityRepository(firestore, context)

        val json = """
[
  {
    "region": "台灣",
    "list": [
      { "name": "國立陽明交通大學", "url": "https://museum.lib.nycu.edu.tw/wp-content/uploads/2025/08/2023%E5%B9%B4%E9%99%BD%E6%98%8E%E4%BA%A4%E5%A4%A7%E6%A0%A1%E5%BE%BD_%E7%B5%84%E5%90%88.png" },
      { "name": "德明財經科技大學", "url": "https://www.takming.edu.tw/CI/CI%E6%A0%A1%E5%BE%BD/A002%E6%97%A5%E8%8B%B1%E6%96%87-%E4%B8%8A%E4%B8%8B%E7%B5%84%E5%90%88/A002%E6%97%A5%E8%8B%B1%E6%96%87-%E4%B8%8A%E4%B8%8B%E7%B5%84%E5%90%88.jpg" },
      { "name": "國立台灣科技大學", "url": "https://www.secretariat.ntust.edu.tw/app/index.php?Action=downloadfile&file=WVhSMFlXTm9Mekl3TDNCMFlWOHpPRE15TUY4NE5ESTRPRFkxWHpNMU16YzRMbkJ1Wnc9PQ==&fname=LOGGYSOKRKDCOOYXEDLKIG24FC30TWLK50FGXSMKGG25WWRKDCMK24TWUSOOOKEGNOWWUT0520FGNK24KOOKQL00" },
      { "name": "國立台中教育大學", "url": "https://career.ntcu.edu.tw/Alumnus/App_Themes/Shared/img/Logo_NTCU.png" },
      { "name": "國立台灣師範大學", "url": "https://iportal.ntnu.edu.tw/ntnu/img/ntnu%20iportal.png" },
      { "name": "國立中央大學", "url": "https://history.seu.edu.cn/_upload/article/images/a4/cb/8192c58747d4b9bd87ff64218f30/acdec91f-cbea-4b39-8081-943468305ffb.png" },
      { "name": "國立台灣體育運動大學", "url": "https://lookaside.fbsbx.com/lookaside/crawler/media/?media_id=421454760006372" },
      { "name": "僑光科技大學", "url": "https://www.ocu.edu.tw/var/file/0/1000/pictures/327/m/mczh-tw800x1200_small39472_790760580185.jpg" },
      { "name": "國立中山大學", "url": "https://storage.googleapis.com/www.taiwantradeshow.com.tw/exhibitor-logo/202305/T-71075075.png" },
      { "name": "國立台灣大學", "url": "http://news.gbimonthly.com/upload/industry/industry_20220510034559_0.jpg" },
      { "name": "國立清華大學", "url": "https://www.nthu.edu.tw//public/images/about10/cis-1-6.jpg" },
      { "name": "國立交通大學", "url": "https://uc.udn.com.tw/photo/2023/05/18/realtime/22127272.jpeg" },
      { "name": "國立成功大學", "url": "https://web.ncku.edu.tw/var/file/0/1000/img/2638/logo-.jpg" },
      { "name": "國立台北教育大學", "url": "https://cdn.scholaro.com/logos/821139-274670-11287870789.jpg" },
      { "name": "國立宜蘭大學", "url": "https://i.ytimg.com/vi/6njGcA2cITI/maxresdefault.jpg" },
      { "name": "國立高雄大學", "url": "https://intro.nuk.edu.tw/var/file/58/1058/img/753/logoflag.jpg" },
      { "name": "輔仁大學", "url": "https://www.adpr.fju.edu.tw/sites/default/files/banner/logo%20all-03.jpg" },
      { "name": "國立嘉義大學", "url": "https://www.ncyu.edu.tw/ncyu/ServerFile/GetByKindEditor/459f4bd3-ba75-4acd-a36b-ed775326fd8b?subjectId=74" },
      { "name": "銘傳大學", "url": "http://www.ncvs.ntpc.edu.tw/upload/_38.png" },
      { "name": "亞洲大學", "url": "https://www.talkorean.com/wp-content/uploads/2021/03/%E4%BA%9E%E6%B4%B2%E5%A4%A7%E5%AD%B8.jpg" },
      { "name": "義守大學", "url": "https://reading.udn.com/readingimg/lib_logo/logo_isu.jpg" },
      { "name": "朝陽科技大學", "url": "https://cts.cyut.edu.tw/oth2018001/Images/RVI/cyut-vi-1-01.png" },
      { "name": "國立台南大學", "url": "https://edufair.fsi.com.my/img/sponsor/157/cover_1583735372.png" },
      { "name": "國立台北護理健康大學", "url": "https://i.ytimg.com/vi/t0WIVm6EDiM/maxresdefault.jpg" },
      { "name": "國立台灣藝術大學", "url": "https://lookaside.fbsbx.com/lookaside/crawler/media/?media_id=1421276148172002" },
      { "name": "國立屏東大學", "url": "https://img.ltn.com.tw/Upload/news/600/2022/02/12/3827853_1_1.jpg" },
      { "name": "台北市立大學", "url": "https://sec.utaipei.edu.tw/var/file/9/1009/pictures/499/m/mczh-tw700x700_large23383_390461030702.png" },
      { "name": "中華大學", "url": "x-raw-image:///ac37b2c8aeec511f2e24926efe5e0560cd59e783fbabcc65fba6a4685c14d126" },
      { "name": "國立台北商業大學", "url": "https://i.ytimg.com/vi/-1b0uX-ZphI/maxresdefault.jpg" },
      { "name": "南台科技大學", "url": "https://www.stust.edu.tw/tc/images/about/logo.png" },
      { "name": "國立屏東科技大學", "url": "https://upload.wikimedia.org/wikipedia/zh/thumb/f/fd/NPUSTLogo.svg/1200px-NPUSTLogo.svg.png" },
      { "name": "靜宜大學", "url": "https://putaiwan.pu.edu.tw/var/file/21/1021/img/827853301.png" },
      { "name": "中原大學", "url": "x-raw-image:///504b63573f561159f8940432f317d5b091f7f31e77f6cb107b603c526a96676a" },
      { "name": "元智大學", "url": "https://i.ytimg.com/vi/8OUgeJzPf6s/maxresdefault.jpg" },
      { "name": "東海大學", "url": "https://www.thu.edu.tw/upload_files/images/%E5%85%AD%E5%8D%81%E4%BA%94%E9%80%B1%E5%B9%B4%E6%A0%A1%E6%85%B6%E4%B8%BB%E8%A6%96%E8%A6%BA-%E7%89%88%E6%9C%AC%E4%BA%8C-1.jpg" },
      { "name": "華夏科技大學", "url": "https://www.peopo.org/files/public/styles/wide/public/images/23729/1345072.jpg.webp?itok=xkTi2Otk" },
      { "name": "健行科技大學", "url": "https://www.uch.edu.tw/var/file/0/1000/img/uchlogo-web.jpg" },
      { "name": "中台科技大學", "url": "https://www.studyintaiwan.org/album/stats_school/7543fb7734486dd4d62d28a7w500.webp" },
      { "name": "長榮大學", "url": "https://media.ct.org.tw/upload/news_article/2020/02/%E6%9C%AA%E5%91%BD%E5%90%8D-11.png?wm=LB" },
      { "name": "長榮科技大學", "url": "https://dweb.cjcu.edu.tw/ShepherdFiles/S0020/Album/Original/20220506142549657.jpg" },
      { "name": "真理大學", "url": "https://upload.wikimedia.org/wikipedia/zh/thumb/2/23/Aletheia_University_Seal.svg/1200px-Aletheia_University_Seal.svg.png" },
      { "name": "輔英科技大學", "url": "https://www.fy.edu.tw/var/file/32/1032/img/3059/387029822.png" },
      { "name": "南榮科技大學", "url": "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e8/Nan_Jeon_University_of_Science_and_Technology.jpg/1200px-Nan_Jeon_University_of_Science_and_Technology.jpg" },
      { "name": "萬能科技大學", "url": "https://www.vnu.edu.tw/images/vnulogo.gif" },
      { "name": "弘光科技大學", "url": "https://dl.hk.edu.tw/hkweb/CIS/img/A01%E5%BD%A2%E8%B1%A1%E6%A8%99%E8%AA%8C%E5%8E%BB%E8%83%8C.png" },
      { "name": "高雄醫學大學", "url": "https://ciae2.kmu.edu.tw/images/INSPIRETALENTS/%E4%B8%AD%E6%96%87%E7%82%BA%E4%B8%BB-%E7%9B%B4%E5%BC%8F-%E6%9C%89%E5%BA%95%E8%89%B2.png" },
      { "name": "大同大學", "url": "http://img.sccnn.com/bimg/338/70483.jpg" }
    ]
  },
  {
    "region": "香港",
    "list": [
      { "name": "香港大學", "url": "https://www.hku.hk/f/page/7562/450p370/Standard_University_Logo_Chinese@750.jpg" },
      { "name": "香港中文大學", "url": "https://60.cuhk.edu.hk/wp-content/uploads/CU60_RGB_withCUHKlogo.png" },
      { "name": "香港科技大學", "url": "https://geco.hkust.edu.hk/files/image_2.png" },
      { "name": "香港理工大學", "url": "https://www.polyu.edu.hk/-/media/department/home/content/about-polyu/university-identity/logo_1200x672_with-bg.jpg?bc=ffffff&h=336&w=600&rev=3737819a9b1f41428c2f8068dd50fc14&hash=1AF9B4C07E024B1358ABFA1C7FFA517C" },
      { "name": "香港城市大學", "url": "https://upload.wikimedia.org/wikipedia/zh/thumb/1/19/City_University_of_Hong_Kong_%282024%29.svg/1200px-City_University_of_Hong_Kong_%282024%29.svg.png" },
      { "name": "香港浸會大學", "url": "https://cpro.hkbu.edu.hk/content/dam/hongkongbaptistuniversity/cpro-assets/image/marketing-communication/hkbu-university-identity/HKBU.jpg" },
      { "name": "香港教育大學", "url": "https://images.sj33.cn/uploads/202012/7-201210012K4316.jpg" },
      { "name": "嶺南大學", "url": "https://images.sj33.cn/uploads/202009/7-200913135TI56.jpg" }
    ]
  },
  {
    "region": "澳門",
    "list": [
      { "name": "澳門大學", "url": "https://www.um.edu.mo/wp-content/uploads/2020/09/Icon_with_note-01.png" },
      { "name": "澳門科技大學", "url": "https://photo.16pic.com/00/06/30/16pic_630352_b.jpg" },
      { "name": "澳門理工大學", "url": "https://www.mpu.edu.mo/WCPTC/images/MPU-logo.png" },
      { "name": "澳門旅遊學院", "url": "x-raw-image:///513b5ee0d62b56f657c5c1c003d2f692bbc340b052ddd1f4d8ff5bf1d40a7c85" },
      { "name": "澳門鏡湖護理學院", "url": "https://lookaside.fbsbx.com/lookaside/crawler/media/?media_id=924754134213336" },
      { "name": "澳門城市大學", "url": "https://images.squarespace-cdn.com/content/v1/5441f484e4b0f6b2529dafec/1600423636720-YRZ5UCZ07A30RF8MYDW8/%E5%9F%8E%E5%B8%82%E5%A4%A7%E5%AD%B8+macau+jobscall.me+recruitment+ad+%E6%BE%B3%E9%96%80%E6%8B%9B%E8%81%98-01.jpg" }
    ]
  },
  {
    "region": "中國大陸",
    "list": [
      { "name": "北京師範大學", "url": "https://images.sj33.cn/uploads/allimg/201401/7-1401291K419.png" },
      { "name": "山東大學", "url": "https://www.brand-china.com/uploadfile/image/20221116/20221116223732_68798.gif" },
      { "name": "中央民族大學", "url": "https://www.sj51.net/wp-content/uploads/2023/04/2023040601210380.png" },
      { "name": "南京大學", "url": "https://120.nju.edu.cn/DFS//file/2022/03/17/20220317172147495jek69d.jpg?iid=55418" },
      { "name": "華南理工大學", "url": "https://images.sj33.cn/uploads/202009/7-200Z91421041I.jpg" },
      { "name": "中國地質大學（北京）", "url": "https://www.cupk.edu.cn/hzfzb/upload/resources/image/2025/10/23/105560.jpg" },
      { "name": "武漢大學", "url": "https://www.urongda.com/og-images/wuhan-university.png" },
      { "name": "北京工業大學", "url": "https://www.zuimeiui.com/res/2023/05-14/23/9bee17a3733325f7959a9260aeb20a5b.jpg" },
      { "name": "高雄應用科技大學", "url": "https://www.nkust.edu.tw/var/file/0/1000/img/513/863661862.png" },
      { "name": "西北工業大學", "url": "https://img.doooor.com/img/forum/202307/05/000642hh99sgwngubxnl9b.jpg" },
      { "name": "北京航空航天大學", "url": "https://www.logoids.com/upload/image/201703/14893833239071211.jpg" },
      { "name": "天津美術學院", "url": "https://images.sj33.cn/uploads/allimg/201404/7-1404011U423519.png" },
      { "name": "上海財經大學", "url": "https://www.logoids.com/upload/image/201704/14910161076102018.jpg" },
      { "name": "中央美術學院", "url": "https://www.cafa.edu.cn/Library/dynamic.images/info/20201142344360.jpg" },
      { "name": "蘇州大學", "url": "https://img.ixintu.com/download/jpg/201912/be3a021e5fc73028c16731481de80759.jpg!ys" },
      { "name": "北京體育大學", "url": "https://pics7.photophoto.cn/08/462/08462547_2.jpg" },
      { "name": "重慶大學", "url": "https://www.logoids.com/upload/image/201704/14914416708006086.jpg" },
      { "name": "廈門大學", "url": "https://www.logoids.com/upload/2016-08/2/2016865424223645.gif" },
      { "name": "天津大學", "url": "https://www.shejiqianyan.com/wp-content/uploads/2025/11/2025111808114270.png" },
      { "name": "四川大學", "url": "https://www.logoids.com/upload/image/201711/15110522983516111.jpg" },
      { "name": "中國科學技術大學", "url": "https://djyszw.ustc.edu.cn/__local/F/C7/DA/62D33DC991763E1D2AA3C651788_90FB792A_AD29.jpg?e=.jpg" },
      { "name": "哈爾濱工業大學", "url": "https://images.sj33.cn/uploads/202303/7-23032G5201S14.png" },
      { "name": "西安交通大學", "url": "http://vi.xjtu.edu.cn/__local/6/DA/64/A01D58C8AD5BDD5BD35DFD42675_CF349B71_1F418.png" },
      { "name": "同濟大學", "url": "https://www.brand-china.com/uploadfile/image/20221114/20221114195654_43811.gif" },
      { "name": "東南大學", "url": "https://images.sj33.cn/uploads/202009/7-200Z9132121P1.jpg" },
      { "name": "華中科技大學", "url": "https://upload.wikimedia.org/wikipedia/zh/thumb/a/ab/Huazhong_University_of_Science_%26_Technology_logo.svg/1200px-Huazhong_University_of_Science_%26_Technology_logo.svg.png" },
      { "name": "吉林大學", "url": "https://images.sj33.cn/uploads/202009/7-200Z9142RO32.jpg" },
      { "name": "蘭州大學", "url": "https://images.sj33.cn/uploads/202009/7-200Z9143250647.jpg" },
      { "name": "東北大學", "url": "https://images.sj33.cn/uploads/202009/7-2009131503033I.jpg" },
      { "name": "湖南大學", "url": "http://xb.hnu.edu.cn/__local/7/AC/45/5FCADE5433978B31BFEE655D134_1AE2A9E1_16D7D.jpg?e=.jpg" },
      { "name": "西北農林科技大學", "url": "https://images.sj33.cn/uploads/202009/7-200Z91441211V.jpg" },
      { "name": "中國農業大學", "url": "https://images.sj33.cn/uploads/202009/7-2009101431294P.jpg" },
      { "name": "國防科技大學", "url": "https://images.sj33.cn/uploads/202009/7-200Z91411031B.jpg" },
      { "name": "中南大學", "url": "https://www.zuimeiui.com/res/2023/05-14/23/a3f576b23295700d2a3a9f5d4129ba92.jpg" },
      { "name": "大連理工大學", "url": "http://images.sj33.cn/uploads/allimg/201402/7-140202222Q43P.png" },
      { "name": "電子科技大學", "url": "https://news.uestc.edu.cn/upload/image/ec005725012b7f439624b6809ee39ee8.png" },
      { "name": "中國海洋大學", "url": "https://images.sj33.cn/uploads/202009/7-200Z9144R0a6.jpg" },
      { "name": "中國人民大學", "url": "https://www.brand-china.com/uploadfile/image/20221115/20221115083407_65694.gif" },
      { "name": "北京理工大學", "url": "https://images.sj33.cn/uploads/202009/7-20091012400B91.jpg" },
      { "name": "北京科技大學", "url": "https://images.sj33.cn/uploads/202009/7-200912132A5508.jpg" },
      { "name": "北京化工大學", "url": "https://images.sj33.cn/uploads/202009/7-200912134S2912.jpg" },
      { "name": "北京郵電大學", "url": "https://logo9.net/userfiles/images/9BJYDUniversity.jpg" },
      { "name": "對外經濟貿易大學", "url": "https://images.sj33.cn/uploads/202009/7-200910125112G6.jpg" },
      { "name": "中國政法大學", "url": "http://img.sccnn.com/bimg/338/70055.jpg" },
      { "name": "北京交通大學", "url": "https://gd-hbimg.huaban.com/eb73b44f1b68ddac29517d7dc67ce5bc50759e8d2bf00-zRRIaU" },
      { "name": "中國石油大學（北京）", "url": "https://images.sj33.cn/uploads/202102/7-21020922195UZ.jpg" },
      { "name": "西南財經大學", "url": "https://www.logoids.com/upload/image/201711/15110536562311597.jpg" },
      { "name": "中南財經政法大學", "url": "https://images.sj33.cn/uploads/202009/7-20091219400Y16.jpg" },
      { "name": "華中師範大學", "url": "https://images.sj33.cn/uploads/202009/7-200911144404G6.jpg" },
      { "name": "武漢理工大學", "url": "http://dzb.whut.edu.cn/cycx/xxbs/xb/201609/W020240920641824148399.png" },
      { "name": "湖南師範大學", "url": "https://images.sj33.cn/uploads/202009/7-200911143935460.jpg" },
      { "name": "西北大學", "url": "https://images.sj33.cn/uploads/202009/7-20091115091J96.jpg" },
      { "name": "陝西師範大學", "url": "https://images.sj33.cn/uploads/202009/7-200911145530962.jpg" },
      { "name": "西南交通大學", "url": "https://images.sj33.cn/uploads/202009/7-2009111519125O.jpg" },
      { "name": "西南石油大學", "url": "https://images.sj33.cn/uploads/202102/7-21020R22921911.jpg" },
      { "name": "雲南大學", "url": "https://images.sj33.cn/uploads/202009/7-20091014122U94.jpg" },
      { "name": "廣西大學", "url": "https://images.sj33.cn/uploads/202011/7-20112009342a13.jpg" },
      { "name": "天津農學院", "url": "https://images.sj33.cn/uploads/202102/7-21022G63J2139.jpg" },
      { "name": "河北工業大學", "url": "https://images.sj33.cn/uploads/202009/7-200912153914Z8.jpg" },
      { "name": "北京工商大學", "url": "https://logo9.net/userfiles/images/9BEIJINGTABU.jpg" },
      { "name": "河北經貿大學", "url": "https://images.sj33.cn/uploads/allimg/201401/7-140129232544E4.png" },
      { "name": "北京第二外國語學院中瑞酒店管理學院", "url": "https://img.dxsbb.com/upFiles/infoImg/school/65.jpg" },
      { "name": "中國民航大學", "url": "https://images.sj33.cn/uploads/202102/7-21022H23T42O.jpg" },
      { "name": "河北中醫藥大學", "url": "https://imgb15.photophoto.cn/20201224/hebeiyikedaxuediyiyiyuanbiaozhitupian-40277714_3.jpg" },
      { "name": "首都體育學院", "url": "https://www.cupes.edu.cn/images/defaultlogo.png" },
      { "name": "中北大學", "url": "https://www.sj51.net/wp-content/uploads/2023/04/2023040210365855.png" },
      { "name": "天津財經大學", "url": "https://www.tjufe.edu.cn/template_files/1/images/about3_img1.png" },
      { "name": "天津科技大學", "url": "https://images.sj33.cn/uploads/allimg/201404/7-1404011HIQB.png" },
      { "name": "河北醫科大學", "url": "https://images.sj33.cn/uploads/202102/7-210209220600217.jpg" },
      { "name": "外交學院", "url": "https://images.sj33.cn/uploads/202012/7-20121023222Y46.jpg" },
      { "name": "天津醫科大學", "url": "https://www.logoids.com/upload/image/201704/14913818754903547.jpg" },
      { "name": "河北農業大學", "url": "https://www.1zj.com/uploadfile/2022/0301/20220301094750885.jpg" },
      { "name": "中華女子學院", "url": "https://upload.wikimedia.org/wikipedia/commons/thumb/3/38/China_Women%27s_University_2014-03-30_100540.jpg/640px-China_Women%27s_University_2014-03-30_100540.jpg" },
      { "name": "華北電力大學", "url": "https://www.3wen.com/userfiles/files/logo/3NORTHCHI.jpg" },
      { "name": "北京聯合大學", "url": "https://pic.nximg.cn/pic/20211009/26753533_203045973100_4.jpg" },
      { "name": "北方工業大學", "url": "https://picb7.photophoto.cn/11/463/11463247_1.jpg" },
      { "name": "首都醫科大學", "url": "https://www.ccmu.edu.cn/pub/ccmu/images/content/2018-01/20180103102330270942.jpg" },
      { "name": "天津城建大學", "url": "https://gd-hbimg.huaban.com/b06ae5a179c31119055363d5649314fda3cb3f024649f-Lab7Bc_fw658" },
      { "name": "中國科學院大學", "url": "https://www.sj51.net/wp-content/uploads/2023/05/2023052508363919.png" },
      { "name": "中國勞動關係學院", "url": "http://img.sccnn.com/bimg/338/70518.jpg" },
      { "name": "天津體育學院", "url": "https://www.sj51.net/wp-content/uploads/2023/05/2023051014194876.png" },
      { "name": "河北大學", "url": "https://images.sj33.cn/uploads/allimg/201401/7-1401291HU9.png" },
      { "name": "天津商業大學", "url": "http://images.sj33.cn/uploads/allimg/201402/7-14020G121131H.png" },
      { "name": "首都師範大學", "url": "https://studyinchina.hk/wp-content/uploads/2020/09/18%E9%A6%96%E9%83%BD%E5%B8%AB%E7%AF%84%E5%A4%A7%E5%AD%B8%E6%A0%A1%E5%BE%BD.jpg" },
      { "name": "燕山大學", "url": "https://images.sj33.cn/uploads/202102/7-210205201TL31.jpg" },
      { "name": "北京林業大學", "url": "https://images.sj33.cn/uploads/202012/7-201210231J2512.jpg" },
      { "name": "河北師範大學", "url": "https://www.sj51.net/wp-content/uploads/2023/03/2023032116015440.png" },
      { "name": "天津音樂學院", "url": "https://www.sj51.net/wp-content/uploads/2023/04/2023040803261897.png" },
      { "name": "中國戲曲學院", "url": "https://images.sj33.cn/uploads/202010/7-2010120R625J6.jpg" },
      { "name": "河北科技大學（金屬材料工程中外合作）", "url": "https://www.brand-china.com/uploadfile/image/20221124/20221124084030_52142.gif" },
      { "name": "天津外國語大學", "url": "https://www.sj51.net/wp-content/uploads/2023/05/2023050214465058.png" },
      { "name": "太原理工大學", "url": "https://www.tyut.edu.cn/__local/5/B6/0E/C10E0697221CC8BC06F8BAA5BD4_EF4C6DB5_3F4D.png" },
      { "name": "上海大學", "url": "https://studyinchina.hk/wp-content/uploads/2020/09/30%E4%B8%8A%E6%B5%B7%E5%A4%A7%E5%AD%B8%E6%A0%A1%E5%BE%BD.png" },
      { "name": "上海科技大學", "url": "https://www.shanghaitech.edu.cn/_upload/article/images/f5/6a/66cb30094e8ca31e0eba980bfce8/b2e57411-7b90-4dc6-9743-fe6fc17848c1_s.jpg" },
      { "name": "上海音樂學院", "url": "https://images.sj33.cn/uploads/202009/7-200910153210610.jpg" },
      { "name": "華東理工大學", "url": "https://studyinchina.hk/wp-content/uploads/2020/09/24%E8%8F%AF%E6%9D%B1%E7%90%86%E5%B7%A5%E5%A4%A7%E5%AD%B8%E6%A0%A1%E5%BE%BD.jpg" },
      { "name": "上海理工大學", "url": "https://logo9.net/userfiles/images/9SHANGHAIUOSFSAT.jpg" },
      { "name": "上海海事大學", "url": "http://img.sccnn.com/bimg/338/69507.jpg" },
      { "name": "上海交通大學醫學院", "url": "https://lookaside.fbsbx.com/lookaside/crawler/media/?media_id=100057314835095" },
      { "name": "上海師範大學", "url": "https://xxgk.shnu.edu.cn/_upload/article/images/c2/8c/824adb7a41ecadab8e519a8ff740/9f7c3e36-4155-4545-b798-b483ba16f827.jpg" },
      { "name": "上海健康醫學院", "url": "https://static.zhoudaosh.com/files////himages/2021/20210430/17f00fe2651c73728cd06349b4cac397.jpg" },
      { "name": "南京理工大學", "url": "https://img.ixintu.com/download/jpg/201912/91d245fc010d33339d182cbdfa961522.jpg!bg" },
      { "name": "南京航空航天大學", "url": "https://www.brand-china.com/uploadfile/image/20221125/20221125073954_34001.gif" },
      { "name": "南京醫科大學", "url": "https://www.sj51.net/wp-content/uploads/2025/07/2025071116271669.png" },
      { "name": "南京郵電大學", "url": "https://images.sj33.cn/uploads/202009/7-200910131G0442.jpg" },
      { "name": "南京師範大學", "url": "https://images.sj33.cn/uploads/202009/7-20091G64529258.jpg" },
      { "name": "南京工業大學", "url": "https://images.sj33.cn/uploads/202009/7-20091215531X33.jpg" },
      { "name": "浙江工業大學", "url": "https://www.sj51.net/wp-content/uploads/2024/02/2024062709095627.png" },
      { "name": "浙江工商大學", "url": "https://images.sj33.cn/uploads/202103/7-21030P93R1953.jpg" },
      { "name": "華南師範大學", "url": "http://images.sj33.cn/uploads/202009/7-200911144K4533.jpg" },
      { "name": "廣州大學", "url": "https://studyinchina.hk/wp-content/uploads/2020/09/50%E5%BB%A3%E5%B7%9E%E5%A4%A7%E5%AD%B8%E6%A0%A1%E5%BE%BD.jpg" },
      { "name": "南方科技大學", "url": "https://images.sj33.cn/uploads/202009/7-200912155001447.jpg" },
      { "name": "深圳大學", "url": "https://www.szu.edu.cn/__local/4/80/FB/E7159633C600D80517DFA769DEC_EEB55FDB_1648E.gif?e=.gif" },
      { "name": "中國礦業大學（北京）", "url": "https://pic1.sucaisucai.com/02/70/02570921_2.jpg" },
      { "name": "中國礦業大學", "url": "http://img.sccnn.com/bimg/338/70786.jpg" },
      { "name": "西安電子科技大學", "url": "https://images.sj33.cn/uploads/202009/7-2009121929215c.jpg" },
      { "name": "長沙理工大學", "url": "https://www.csust.edu.cn/__local/7/C8/74/F61F8D48619C6F56082AEC0DADC_9764DD1C_1548D.png" },
      { "name": "武漢紡織大學", "url": "https://gd-hbimg.huaban.com/b1ef5f9e147b30c81f66e5184ac4ec372af5a8368f73-JYSObs_fw658" },
      { "name": "中國石油大學（華東）", "url": "https://images.sj33.cn/uploads/202102/7-2102092215244K.jpg" }
    ]
  }
]
        """.trimIndent()

        val res = repo.importUniversitiesFromJson(json, dryRun = false)
        Log.i("UniversityImportTest", "Import result: $res")
        assertTrue(res.isSuccess)
    }
}

