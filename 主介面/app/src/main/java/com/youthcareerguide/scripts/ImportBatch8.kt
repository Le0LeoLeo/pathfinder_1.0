package com.youthcareerguide.scripts

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class ImportBatch8 {
    private val firestore = FirebaseFirestore.getInstance()
    private val TAG = "ImportBatch8"
    
    suspend fun importBatch8(): Result<String> {
        return try {
            Log.d(TAG, "========================================")
            Log.d(TAG, "開始第 8 批大學資料導入")
            Log.d(TAG, "========================================")
            
            val universitiesJson = """
[
  {
    "address": "臺北市大安區羅斯福路四段1號",
    "city": "臺北市",
    "contact": {
      "email": "admissions@ntu.edu.tw",
      "fax": null,
      "phone": "02-33663366"
    },
    "district": "大安區",
    "founded": 1928,
    "images": null,
    "metadata": {
      "disciplines": ["機械工程", "電機工程", "電子工程", "資訊工程", "化學工程", "材料科學與工程", "生物醫學工程", "臨床醫學", "基礎醫學", "藥學", "經濟學", "法學", "中國語言文學", "外國語言文學", "歷史學", "哲學", "管理科學", "工商管理"]
    },
    "name": "國立臺灣大學",
    "nameEn": "National Taiwan University",
    "ranking": {
      "domestic": 3,
      "lastUpdated": null,
      "qs": 1060,
      "timesHigherEd": 152
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 50000,
        "perYear": 100000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 45000,
        "perYear": 90000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ntu.edu.tw"
  },
  {
    "address": "西安市長安區西長安街618號",
    "city": "西安市",
    "contact": {
      "email": "admissions@xidian.edu.cn",
      "fax": null,
      "phone": "029-81891206"
    },
    "district": "長安區",
    "founded": 1931,
    "images": null,
    "metadata": {
      "disciplines": ["電子科學與技術", "信息與通信工程", "計算機科學與技術", "控制科學與工程", "機械工程", "材料科學與工程", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "西安電子科技大學",
    "nameEn": "Xidian University",
    "ranking": {
      "domestic": 77,
      "lastUpdated": null,
      "qs": 1070,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.xidian.edu.cn"
  },
  {
    "address": "長沙市岳麓區瀟湘中路283號",
    "city": "長沙市",
    "contact": {
      "email": "admissions@csust.edu.cn",
      "fax": null,
      "phone": "0731-85258375"
    },
    "district": "岳麓區",
    "founded": 1956,
    "images": null,
    "metadata": {
      "disciplines": ["土木工程", "交通運輸工程", "機械工程", "電機工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "環境科學與工程", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "長沙理工大學",
    "nameEn": "Changsha University of Science and Technology",
    "ranking": {
      "domestic": 78,
      "lastUpdated": null,
      "qs": 1080,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.csust.edu.cn"
  },
  {
    "address": "武漢市江夏區文化大道717號",
    "city": "武漢市",
    "contact": {
      "email": "admissions@wtu.edu.cn",
      "fax": null,
      "phone": "027-81652037"
    },
    "district": "江夏區",
    "founded": 1972,
    "images": null,
    "metadata": {
      "disciplines": ["輕工技術與工程", "化學工程與技術", "機械工程", "材料科學與工程", "環境科學與工程", "計算機科學與技術", "管理科學與工程", "工商管理", "數學", "物理學", "化學"]
    },
    "name": "武漢紡織大學",
    "nameEn": "Wuhan Textile University",
    "ranking": {
      "domestic": 79,
      "lastUpdated": null,
      "qs": 1090,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.wtu.edu.cn"
  },
  {
    "address": "北京市昌平區府學路27號",
    "city": "北京市",
    "contact": {
      "email": "admissions@cupk.edu.cn",
      "fax": null,
      "phone": "010-69738080"
    },
    "district": "昌平區",
    "founded": 1958,
    "images": null,
    "metadata": {
      "disciplines": ["地質資源與地質工程", "石油與天然氣工程", "化學工程與技術", "環境科學與工程", "機械工程", "計算機科學與技術", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "中國石油大學（華東）",
    "nameEn": "China University of Petroleum (East China)",
    "ranking": {
      "domestic": 80,
      "lastUpdated": null,
      "qs": 1100,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.upc.edu.cn"
  },
  {
    "address": "哈爾濱市南崗區南通大街145號",
    "city": "哈爾濱市",
    "contact": {
      "email": "admissions@hit.edu.cn",
      "fax": null,
      "phone": "0451-86414671"
    },
    "district": "南崗區",
    "founded": 1920,
    "images": null,
    "metadata": {
      "disciplines": ["機械工程", "航空宇航科學與技術", "材料科學與工程", "電機工程", "電子科學與技術", "信息與通信工程", "控制科學與工程", "計算機科學與技術", "土木工程", "管理科學與工程", "工商管理", "數學", "物理學", "化學"]
    },
    "name": "哈爾濱工業大學",
    "nameEn": "Harbin Institute of Technology",
    "ranking": {
      "domestic": 81,
      "lastUpdated": null,
      "qs": 1110,
      "timesHigherEd": 168
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.hit.edu.cn"
  },
  {
    "address": "北京市海淀區西土城路10號",
    "city": "北京市",
    "contact": {
      "email": "admissions@buct.edu.cn",
      "fax": null,
      "phone": "010-64434788"
    },
    "district": "海淀區",
    "founded": 1958,
    "images": null,
    "metadata": {
      "disciplines": ["化學工程與技術", "材料科學與工程", "機械工程", "環境科學與工程", "計算機科學與技術", "管理科學與工程", "工商管理", "數學", "物理學", "化學"]
    },
    "name": "北京化工大學",
    "nameEn": "Beijing University of Chemical Technology",
    "ranking": {
      "domestic": 82,
      "lastUpdated": null,
      "qs": 1120,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.buct.edu.cn"
  },
  {
    "address": "北京市海淀區學院路30號",
    "city": "北京市",
    "contact": {
      "email": "admissions@buct.edu.cn",
      "fax": null,
      "phone": "010-62388888"
    },
    "district": "海淀區",
    "founded": 1958,
    "images": null,
    "metadata": {
      "disciplines": ["地質資源與地質工程", "礦業工程", "環境科學與工程", "機械工程", "材料科學與工程", "計算機科學與技術", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "中國地質大學（北京）",
    "nameEn": "China University of Geosciences (Beijing)",
    "ranking": {
      "domestic": 83,
      "lastUpdated": null,
      "qs": 1130,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.cugb.edu.cn"
  },
  {
    "address": "武漢市洪山區八一路299號",
    "city": "武漢市",
    "contact": {
      "email": "admissions@cug.edu.cn",
      "fax": null,
      "phone": "027-67885153"
    },
    "district": "洪山區",
    "founded": 1952,
    "images": null,
    "metadata": {
      "disciplines": ["地質學", "地質資源與地質工程", "礦業工程", "環境科學與工程", "測繪科學與技術", "計算機科學與技術", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "中國地質大學（武漢）",
    "nameEn": "China University of Geosciences (Wuhan)",
    "ranking": {
      "domestic": 84,
      "lastUpdated": null,
      "qs": 1140,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.cug.edu.cn"
  },
  {
    "address": "北京市海淀區北四環中路269號",
    "city": "北京市",
    "contact": {
      "email": "admissions@bua.edu.cn",
      "fax": null,
      "phone": "010-62336000"
    },
    "district": "海淀區",
    "founded": 1956,
    "images": null,
    "metadata": {
      "disciplines": ["測繪科學與技術", "土木工程", "機械工程", "電機工程", "電子科學與技術", "計算機科學與技術", "環境科學與工程", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "北京建築大學",
    "nameEn": "Beijing University of Civil Engineering and Architecture",
    "ranking": {
      "domestic": 85,
      "lastUpdated": null,
      "qs": 1150,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.bucea.edu.cn"
  },
  {
    "address": "天津市津南區海河教育園區雅觀路135號",
    "city": "天津市",
    "contact": {
      "email": "admissions@tju.edu.cn",
      "fax": null,
      "phone": "022-27405486"
    },
    "district": "津南區",
    "founded": 1895,
    "images": null,
    "metadata": {
      "disciplines": ["化學工程與技術", "機械工程", "材料科學與工程", "電機工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "控制科學與工程", "建築學", "管理科學與工程", "工商管理", "數學", "物理學", "化學"]
    },
    "name": "天津大學",
    "nameEn": "Tianjin University",
    "ranking": {
      "domestic": 86,
      "lastUpdated": null,
      "qs": 1160,
      "timesHigherEd": 172
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.tju.edu.cn"
  },
  {
    "address": "天津市南開區衛津路94號",
    "city": "天津市",
    "contact": {
      "email": "admissions@nankai.edu.cn",
      "fax": null,
      "phone": "022-23504845"
    },
    "district": "南開區",
    "founded": 1919,
    "images": null,
    "metadata": {
      "disciplines": ["化學", "數學", "物理學", "生物學", "計算機科學與技術", "經濟學", "金融學", "管理科學與工程", "工商管理", "公共管理", "哲學", "法學", "中國語言文學", "外國語言文學", "歷史學"]
    },
    "name": "南開大學",
    "nameEn": "Nankai University",
    "ranking": {
      "domestic": 87,
      "lastUpdated": null,
      "qs": 1170,
      "timesHigherEd": 151
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.nankai.edu.cn"
  },
  {
    "address": "北京市海淀區清華園1號",
    "city": "北京市",
    "contact": {
      "email": "admissions@bnu.edu.cn",
      "fax": null,
      "phone": "010-58807908"
    },
    "district": "海淀區",
    "founded": 1902,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "外國語言文學", "歷史學", "哲學", "社會學", "數學", "物理學", "化學", "生物學", "地理學", "環境科學", "計算機科學與技術", "管理科學與工程", "公共管理"]
    },
    "name": "北京師範大學",
    "nameEn": "Beijing Normal University",
    "ranking": {
      "domestic": 88,
      "lastUpdated": null,
      "qs": 1180,
      "timesHigherEd": 177
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.bnu.edu.cn"
  },
  {
    "address": "北京市海淀區中關村南大街27號",
    "city": "北京市",
    "contact": {
      "email": "admissions@ruc.edu.cn",
      "fax": null,
      "phone": "010-62511081"
    },
    "district": "海淀區",
    "founded": 1937,
    "images": null,
    "metadata": {
      "disciplines": ["經濟學", "法學", "哲學", "社會學", "政治學", "中國語言文學", "外國語言文學", "歷史學", "新聞傳播學", "管理科學與工程", "工商管理", "公共管理", "統計學"]
    },
    "name": "中國人民大學",
    "nameEn": "Renmin University of China",
    "ranking": {
      "domestic": 89,
      "lastUpdated": null,
      "qs": 1190,
      "timesHigherEd": 152
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ruc.edu.cn"
  },
  {
    "address": "北京市海淀區中關村大街59號",
    "city": "北京市",
    "contact": {
      "email": "admissions@bit.edu.cn",
      "fax": null,
      "phone": "010-68913345"
    },
    "district": "海淀區",
    "founded": 1940,
    "images": null,
    "metadata": {
      "disciplines": ["機械工程", "電機工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "控制科學與工程", "航空宇航科學與技術", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "北京理工大學",
    "nameEn": "Beijing Institute of Technology",
    "ranking": {
      "domestic": 90,
      "lastUpdated": null,
      "qs": 1200,
      "timesHigherEd": 177
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.bit.edu.cn"
  },
  {
    "address": "北京市海淀區清華園1號",
    "city": "北京市",
    "contact": {
      "email": "admissions@buaa.edu.cn",
      "fax": null,
      "phone": "010-82317699"
    },
    "district": "海淀區",
    "founded": 1952,
    "images": null,
    "metadata": {
      "disciplines": ["航空宇航科學與技術", "機械工程", "電機工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "控制科學與工程", "材料科學與工程", "管理科學與工程", "數學", "物理學"]
    },
    "name": "北京航空航天大學",
    "nameEn": "Beihang University",
    "ranking": {
      "domestic": 91,
      "lastUpdated": null,
      "qs": 1210,
      "timesHigherEd": 151
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.buaa.edu.cn"
  },
  {
    "address": "北京市海淀區西三環北路105號",
    "city": "北京市",
    "contact": {
      "email": "admissions@bjtu.edu.cn",
      "fax": null,
      "phone": "010-51688441"
    },
    "district": "海淀區",
    "founded": 1896,
    "images": null,
    "metadata": {
      "disciplines": ["交通運輸工程", "土木工程", "機械工程", "電機工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "北京交通大學",
    "nameEn": "Beijing Jiaotong University",
    "ranking": {
      "domestic": 92,
      "lastUpdated": null,
      "qs": 1220,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.bjtu.edu.cn"
  },
  {
    "address": "北京市海淀區上園村3號",
    "city": "北京市",
    "contact": {
      "email": "admissions@ustb.edu.cn",
      "fax": null,
      "phone": "010-62332533"
    },
    "district": "海淀區",
    "founded": 1952,
    "images": null,
    "metadata": {
      "disciplines": ["冶金工程", "材料科學與工程", "機械工程", "礦業工程", "計算機科學與技術", "控制科學與工程", "環境科學與工程", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "北京科技大學",
    "nameEn": "University of Science and Technology Beijing",
    "ranking": {
      "domestic": 93,
      "lastUpdated": null,
      "qs": 1230,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ustb.edu.cn"
  },
  {
    "address": "北京市東城區北池子大街76號",
    "city": "北京市",
    "contact": {
      "email": "admissions@bfsu.edu.cn",
      "fax": null,
      "phone": "010-88816215"
    },
    "district": "東城區",
    "founded": 1941,
    "images": null,
    "metadata": {
      "disciplines": ["外國語言文學", "中國語言文學", "新聞傳播學", "法學", "經濟學", "管理科學與工程", "工商管理", "國際關係", "翻譯"]
    },
    "name": "北京外國語大學",
    "nameEn": "Beijing Foreign Studies University",
    "ranking": {
      "domestic": 94,
      "lastUpdated": null,
      "qs": 1240,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.bfsu.edu.cn"
  },
  {
    "address": "北京市海淀區新街口外大街19號",
    "city": "北京市",
    "contact": {
      "email": "admissions@blcu.edu.cn",
      "fax": null,
      "phone": "010-82303901"
    },
    "district": "海淀區",
    "founded": 1962,
    "images": null,
    "metadata": {
      "disciplines": ["外國語言文學", "中國語言文學", "語言學及應用語言學", "教育學", "計算機科學與技術", "新聞傳播學", "管理科學與工程"]
    },
    "name": "北京語言大學",
    "nameEn": "Beijing Language and Culture University",
    "ranking": {
      "domestic": 95,
      "lastUpdated": null,
      "qs": 1250,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.blcu.edu.cn"
  },
  {
    "address": "北京市昌平區沙河高教園區",
    "city": "北京市",
    "contact": {
      "email": "admissions@bupt.edu.cn",
      "fax": null,
      "phone": "010-62281949"
    },
    "district": "昌平區",
    "founded": 1955,
    "images": null,
    "metadata": {
      "disciplines": ["信息與通信工程", "電子科學與技術", "計算機科學與技術", "控制科學與工程", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "北京郵電大學",
    "nameEn": "Beijing University of Posts and Telecommunications",
    "ranking": {
      "domestic": 96,
      "lastUpdated": null,
      "qs": 1260,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.bupt.edu.cn"
  },
  {
    "address": "北京市海淀區學院路37號",
    "city": "北京市",
    "contact": {
      "email": "admissions@cumtb.edu.cn",
      "fax": null,
      "phone": "010-62331477"
    },
    "district": "海淀區",
    "founded": 1909,
    "images": null,
    "metadata": {
      "disciplines": ["礦業工程", "地質資源與地質工程", "環境科學與工程", "機械工程", "計算機科學與技術", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "中國礦業大學（北京）",
    "nameEn": "China University of Mining and Technology (Beijing)",
    "ranking": {
      "domestic": 97,
      "lastUpdated": null,
      "qs": 1270,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.cumtb.edu.cn"
  },
  {
    "address": "徐州市泉山區金山东路1號",
    "city": "徐州市",
    "contact": {
      "email": "admissions@cumt.edu.cn",
      "fax": null,
      "phone": "0516-83591555"
    },
    "district": "泉山區",
    "founded": 1909,
    "images": null,
    "metadata": {
      "disciplines": ["礦業工程", "地質資源與地質工程", "環境科學與工程", "機械工程", "計算機科學與技術", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "中國礦業大學",
    "nameEn": "China University of Mining and Technology",
    "ranking": {
      "domestic": 98,
      "lastUpdated": null,
      "qs": 1280,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.cumt.edu.cn"
  },
  {
    "address": "北京市海淀區清華園1號",
    "city": "北京市",
    "contact": {
      "email": "admissions@cafa.edu.cn",
      "fax": null,
      "phone": "010-64771056"
    },
    "district": "海淀區",
    "founded": 1918,
    "images": null,
    "metadata": {
      "disciplines": ["美術學", "設計學", "藝術學理論", "建築學", "中國語言文學"]
    },
    "name": "中央美術學院",
    "nameEn": "Central Academy of Fine Arts",
    "ranking": {
      "domestic": 99,
      "lastUpdated": null,
      "qs": 1290,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 12000,
        "perYear": 24000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.cafa.edu.cn"
  },
  {
    "address": "北京市朝陽區定福莊東街1號",
    "city": "北京市",
    "contact": {
      "email": "admissions@cufe.edu.cn",
      "fax": null,
      "phone": "010-61776000"
    },
    "district": "朝陽區",
    "founded": 1949,
    "images": null,
    "metadata": {
      "disciplines": ["經濟學", "金融學", "會計學", "管理科學與工程", "工商管理", "公共管理", "統計學", "法學", "中國語言文學"]
    },
    "name": "中央財經大學",
    "nameEn": "Central University of Finance and Economics",
    "ranking": {
      "domestic": 100,
      "lastUpdated": null,
      "qs": 1300,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.cufe.edu.cn"
  },
  {
    "address": "北京市東城區東長安街1號",
    "city": "北京市",
    "contact": {
      "email": "admissions@ouchn.edu.cn",
      "fax": null,
      "phone": "010-57519170"
    },
    "district": "東城區",
    "founded": 1978,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "管理科學與工程", "工商管理", "公共管理", "計算機科學與技術", "經濟學", "法學", "中國語言文學", "外國語言文學"]
    },
    "name": "國家開放大學",
    "nameEn": "The Open University of China",
    "ranking": {
      "domestic": 101,
      "lastUpdated": null,
      "qs": 1310,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ouchn.edu.cn"
  },
  {
    "address": "北京市朝陽區花家地街12號",
    "city": "北京市",
    "contact": {
      "email": "admissions@cmic.edu.cn",
      "fax": null,
      "phone": "010-64781188"
    },
    "district": "朝陽區",
    "founded": 1951,
    "images": null,
    "metadata": {
      "disciplines": ["音樂與舞蹈學", "戲劇與影視學", "美術學", "設計學", "藝術學理論"]
    },
    "name": "中央音樂學院",
    "nameEn": "Central Conservatory of Music",
    "ranking": {
      "domestic": 102,
      "lastUpdated": null,
      "qs": 1320,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 12000,
        "perYear": 24000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ccom.edu.cn"
  },
  {
    "address": "上海市徐匯區梅隴路130號",
    "city": "上海市",
    "contact": {
      "email": "admissions@ecnu.edu.cn",
      "fax": null,
      "phone": "021-62232288"
    },
    "district": "徐匯區",
    "founded": 1951,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "外國語言文學", "歷史學", "哲學", "數學", "物理學", "化學", "生物學", "地理學", "計算機科學與技術", "管理科學與工程", "公共管理"]
    },
    "name": "華東師範大學",
    "nameEn": "East China Normal University",
    "ranking": {
      "domestic": 103,
      "lastUpdated": null,
      "qs": 1330,
      "timesHigherEd": 201
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ecnu.edu.cn"
  },
  {
    "address": "上海市楊浦區國定路777號",
    "city": "上海市",
    "contact": {
      "email": "admissions@shu.edu.cn",
      "fax": null,
      "phone": "021-66136699"
    },
    "district": "楊浦區",
    "founded": 1922,
    "images": null,
    "metadata": {
      "disciplines": ["中國語言文學", "外國語言文學", "歷史學", "哲學", "社會學", "新聞傳播學", "管理科學與工程", "工商管理", "計算機科學與技術", "數學", "物理學", "化學"]
    },
    "name": "上海大學",
    "nameEn": "Shanghai University",
    "ranking": {
      "domestic": 104,
      "lastUpdated": null,
      "qs": 1340,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.shu.edu.cn"
  },
  {
    "address": "上海市浦東新區張江高科技園區科苑路1515號",
    "city": "上海市",
    "contact": {
      "email": "admissions@shanghaitech.edu.cn",
      "fax": null,
      "phone": "021-20685000"
    },
    "district": "浦東新區",
    "founded": 2013,
    "images": null,
    "metadata": {
      "disciplines": ["計算機科學與技術", "電子科學與技術", "信息與通信工程", "材料科學與工程", "化學", "物理學", "生物學", "數學"]
    },
    "name": "上海科技大學",
    "nameEn": "ShanghaiTech University",
    "ranking": {
      "domestic": 105,
      "lastUpdated": null,
      "qs": 1350,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.shanghaitech.edu.cn"
  },
  {
    "address": "上海市靜安區長安路1138號",
    "city": "上海市",
    "contact": {
      "email": "admissions@shcmusic.edu.cn",
      "fax": null,
      "phone": "021-62470560"
    },
    "district": "靜安區",
    "founded": 1927,
    "images": null,
    "metadata": {
      "disciplines": ["音樂與舞蹈學", "戲劇與影視學", "藝術學理論"]
    },
    "name": "上海音樂學院",
    "nameEn": "Shanghai Conservatory of Music",
    "ranking": {
      "domestic": 106,
      "lastUpdated": null,
      "qs": 1360,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 12000,
        "perYear": 24000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.shcmusic.edu.cn"
  },
  {
    "address": "上海市閔行區法華鎮路500號",
    "city": "上海市",
    "contact": {
      "email": "admissions@ecust.edu.cn",
      "fax": null,
      "phone": "021-64252767"
    },
    "district": "閔行區",
    "founded": 1952,
    "images": null,
    "metadata": {
      "disciplines": ["化學工程與技術", "材料科學與工程", "機械工程", "環境科學與工程", "計算機科學與技術", "管理科學與工程", "工商管理", "數學", "物理學", "化學"]
    },
    "name": "華東理工大學",
    "nameEn": "East China University of Science and Technology",
    "ranking": {
      "domestic": 107,
      "lastUpdated": null,
      "qs": 1370,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.ecust.edu.cn"
  },
  {
    "address": "上海市楊浦區軍工路516號",
    "city": "上海市",
    "contact": {
      "email": "admissions@usst.edu.cn",
      "fax": null,
      "phone": "021-55271085"
    },
    "district": "楊浦區",
    "founded": 1906,
    "images": null,
    "metadata": {
      "disciplines": ["機械工程", "材料科學與工程", "電機工程", "電子科學與技術", "計算機科學與技術", "環境科學與工程", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "上海理工大學",
    "nameEn": "University of Shanghai for Science and Technology",
    "ranking": {
      "domestic": 108,
      "lastUpdated": null,
      "qs": 1380,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.usst.edu.cn"
  },
  {
    "address": "上海市浦東新區海港大道1550號",
    "city": "上海市",
    "contact": {
      "email": "admissions@smu.edu.cn",
      "fax": null,
      "phone": "021-38282000"
    },
    "district": "浦東新區",
    "founded": 1909,
    "images": null,
    "metadata": {
      "disciplines": ["交通運輸工程", "船舶與海洋工程", "機械工程", "電機工程", "計算機科學與技術", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "上海海事大學",
    "nameEn": "Shanghai Maritime University",
    "ranking": {
      "domestic": 109,
      "lastUpdated": null,
      "qs": 1390,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.shmtu.edu.cn"
  },
  {
    "address": "上海市徐匯區華山路1954號",
    "city": "上海市",
    "contact": {
      "email": "admissions@sjtu.edu.cn",
      "fax": null,
      "phone": "021-62932429"
    },
    "district": "徐匯區",
    "founded": 1907,
    "images": null,
    "metadata": {
      "disciplines": ["臨床醫學", "基礎醫學", "藥學", "口腔醫學", "公共衛生與預防醫學", "生物醫學工程", "管理科學與工程"]
    },
    "name": "上海交通大學醫學院",
    "nameEn": "Shanghai Jiao Tong University School of Medicine",
    "ranking": {
      "domestic": 110,
      "lastUpdated": null,
      "qs": 1400,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 12000,
        "perYear": 24000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.shsmu.edu.cn"
  },
  {
    "address": "上海市普陀區宜昌路1575號",
    "city": "上海市",
    "contact": {
      "email": "admissions@shnu.edu.cn",
      "fax": null,
      "phone": "021-64322630"
    },
    "district": "普陀區",
    "founded": 1954,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "外國語言文學", "歷史學", "哲學", "數學", "物理學", "化學", "生物學", "地理學", "計算機科學與技術", "管理科學與工程"]
    },
    "name": "上海師範大學",
    "nameEn": "Shanghai Normal University",
    "ranking": {
      "domestic": 111,
      "lastUpdated": null,
      "qs": 1410,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 9000,
        "perYear": 18000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.shnu.edu.cn"
  },
  {
    "address": "上海市浦東新區南匯新城鎮環湖西一路99號",
    "city": "上海市",
    "contact": {
      "email": "admissions@sumhs.edu.cn",
      "fax": null,
      "phone": "021-65881999"
    },
    "district": "浦東新區",
    "founded": 1956,
    "images": null,
    "metadata": {
      "disciplines": ["臨床醫學", "基礎醫學", "藥學", "公共衛生與預防醫學", "護理學", "生物醫學工程"]
    },
    "name": "上海健康醫學院",
    "nameEn": "Shanghai University of Medicine & Health Sciences",
    "ranking": {
      "domestic": 112,
      "lastUpdated": null,
      "qs": 1420,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 12000,
        "perYear": 24000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.sumhs.edu.cn"
  },
  {
    "address": "南京市棲霞區文苑路9號",
    "city": "南京市",
    "contact": {
      "email": "admissions@njust.edu.cn",
      "fax": null,
      "phone": "025-84315036"
    },
    "district": "棲霞區",
    "founded": 1953,
    "images": null,
    "metadata": {
      "disciplines": ["機械工程", "材料科學與工程", "電機工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "控制科學與工程", "管理科學與工程", "數學", "物理學"]
    },
    "name": "南京理工大學",
    "nameEn": "Nanjing University of Science and Technology",
    "ranking": {
      "domestic": 113,
      "lastUpdated": null,
      "qs": 1430,
      "timesHigherEd": 401
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.njust.edu.cn"
  },
  {
    "address": "南京市江寧區龍眠大道100號",
    "city": "南京市",
    "contact": {
      "email": "admissions@nua.edu.cn",
      "fax": null,
      "phone": "025-83492333"
    },
    "district": "江寧區",
    "founded": 1902,
    "images": null,
    "metadata": {
      "disciplines": ["航空宇航科學與技術", "機械工程", "電機工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "控制科學與工程", "管理科學與工程", "數學", "物理學"]
    },
    "name": "南京航空航天大學",
    "nameEn": "Nanjing University of Aeronautics and Astronautics",
    "ranking": {
      "domestic": 114,
      "lastUpdated": null,
      "qs": 1440,
      "timesHigherEd": 301
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "CNY",
        "perSemester": 11000,
        "perYear": 22000
      },
      "undergraduate": {
        "currency": "CNY",
        "perSemester": 10000,
        "perYear": 20000
      }
    },
    "type": "PUBLIC",
    "website": "https://www.nuaa.edu.cn"
  }
]
            """.trimIndent()
            
            val jsonArray = JSONArray(universitiesJson)
            val totalCount = jsonArray.length()
            var successCount = 0
            var skipCount = 0
            var errorCount = 0
            
            Log.d(TAG, "總共需要導入 $totalCount 所大學")
            Log.d(TAG, "========================================")
            
            for (i in 0 until totalCount) {
                val university = jsonArray.getJSONObject(i)
                val name = university.getString("name")
                val ranking = university.getJSONObject("ranking").getInt("domestic")
                val city = university.getString("city")
                val website = university.getString("website")
                
                Log.d(TAG, "[${i + 1}/$totalCount] 處理: $name (排名 #$ranking)")
                Log.d(TAG, "   📍 位置: $city")
                Log.d(TAG, "   🔗 網站: $website")
                
                try {
                    // 檢查是否已存在
                    val querySnapshot = firestore.collection("universities")
                        .whereEqualTo("name", name)
                        .get()
                        .await()
                    
                    if (querySnapshot.isEmpty) {
                        // 轉換 JSON 為 Map
                        val data = jsonToMap(university)
                        
                        // 寫入 Firebase
                        firestore.collection("universities")
                            .add(data)
                            .await()
                        
                        successCount++
                        Log.d(TAG, "   ✅ 導入成功")
                    } else {
                        skipCount++
                        Log.d(TAG, "   ⏭️ 已存在，跳過")
                    }
                } catch (e: Exception) {
                    errorCount++
                    Log.e(TAG, "   ❌ 導入失敗: ${e.message}", e)
                }
                
                // 延遲避免請求過快
                delay(100)
            }
            
            Log.d(TAG, "========================================")
            Log.d(TAG, "第 8 批導入完成")
            Log.d(TAG, "✅ 成功: $successCount 所")
            Log.d(TAG, "⏭️ 跳過: $skipCount 所")
            Log.d(TAG, "❌ 失敗: $errorCount 所")
            Log.d(TAG, "========================================")
            
            Result.success("第 8 批導入完成：成功 $successCount 所，跳過 $skipCount 所，失敗 $errorCount 所")
            
        } catch (e: Exception) {
            Log.e(TAG, "第 8 批導入失敗", e)
            Result.failure(e)
        }
    }
    
    private fun jsonToMap(jsonObject: JSONObject): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()
        val keys = jsonObject.keys()
        
        while (keys.hasNext()) {
            val key = keys.next()
            val value = jsonObject.opt(key)
            
            map[key] = when (value) {
                is JSONObject -> jsonToMap(value)
                is JSONArray -> jsonArrayToList(value)
                JSONObject.NULL -> null
                else -> value
            }
        }
        
        return map
    }
    
    private fun jsonArrayToList(jsonArray: JSONArray): List<Any?> {
        val list = mutableListOf<Any?>()
        
        for (i in 0 until jsonArray.length()) {
            val value = jsonArray.opt(i)
            
            list.add(when (value) {
                is JSONObject -> jsonToMap(value)
                is JSONArray -> jsonArrayToList(value)
                JSONObject.NULL -> null
                else -> value
            })
        }
        
        return list
    }
}

