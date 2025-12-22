package com.youthcareerguide.scripts

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * 第 7 批大學資料導入
 * 包含：
 * - 中國大學（排名 115-143，29 所）
 * 
 * 總計：29 所
 * 
 * @author System
 * @since 2025-10-26
 */
class ImportBatch7 {
    
    companion object {
        private const val TAG = "ImportBatch7"
    }
    
    private val firestore = FirebaseFirestore.getInstance()
    
    data class ImportResult(
        val successCount: Int,
        val failureCount: Int,
        val skippedCount: Int,
        val totalCount: Int,
        val durationMs: Long
    )
    
    /**
     * 執行第 7 批資料導入
     */
    suspend fun importBatch7(): ImportResult = withContext(Dispatchers.IO) {
        Log.d(TAG, "========================================")
        Log.d(TAG, "開始執行第 7 批大學資料導入")
        Log.d(TAG, "========================================")
        
        val startTime = System.currentTimeMillis()
        
        var successCount = 0
        var failureCount = 0
        var skippedCount = 0
        
        // 中國大學資料（排名 115-143）
        val universitiesJson = """
[
  {
    "address": "南京市鼓樓區中山路439號",
    "city": "南京市",
    "contact": {
      "email": "admissions@nju.edu.cn",
      "fax": null,
      "phone": "025-83313678"
    },
    "district": "鼓樓區",
    "founded": 1915,
    "images": null,
    "metadata": {
      "disciplines": ["臨床醫學", "基礎醫學", "藥學", "公共衛生與預防醫學", "口腔醫學", "生物醫學工程"]
    },
    "name": "南京醫科大學",
    "nameEn": "Nanjing Medical University",
    "ranking": {
      "domestic": 115,
      "lastUpdated": null,
      "qs": 1450,
      "timesHigherEd": 301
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
    "website": "https://www.njmu.edu.cn"
  },
  {
    "address": "南京市江寧區龍眠大道200號",
    "city": "南京市",
    "contact": {
      "email": "admissions@njupt.edu.cn",
      "fax": null,
      "phone": "025-85866888"
    },
    "district": "江寧區",
    "founded": 1958,
    "images": null,
    "metadata": {
      "disciplines": ["信息與通信工程", "電子科學與技術", "計算機科學與技術", "控制科學與工程", "管理科學與工程", "數學", "物理學"]
    },
    "name": "南京郵電大學",
    "nameEn": "Nanjing University of Posts and Telecommunications",
    "ranking": {
      "domestic": 116,
      "lastUpdated": null,
      "qs": 1460,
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
    "website": "https://www.njupt.edu.cn"
  },
  {
    "address": "南京市棲霞區仙林大道163號",
    "city": "南京市",
    "contact": {
      "email": "admissions@njnu.edu.cn",
      "fax": null,
      "phone": "025-83720759"
    },
    "district": "棲霞區",
    "founded": 1902,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "外國語言文學", "歷史學", "哲學", "數學", "物理學", "化學", "生物學", "地理學", "計算機科學與技術", "管理科學與工程"]
    },
    "name": "南京師範大學",
    "nameEn": "Nanjing Normal University",
    "ranking": {
      "domestic": 117,
      "lastUpdated": null,
      "qs": 1470,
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
    "website": "https://www.njnu.edu.cn"
  },
  {
    "address": "南京市江寧區佛城西路8號",
    "city": "南京市",
    "contact": {
      "email": "admissions@njust.edu.cn",
      "fax": null,
      "phone": "025-84303232"
    },
    "district": "江寧區",
    "founded": 1952,
    "images": null,
    "metadata": {
      "disciplines": ["化學工程與技術", "材料科學與工程", "機械工程", "環境科學與工程", "計算機科學與技術", "管理科學與工程", "數學", "物理學", "化學"]
    },
    "name": "南京工業大學",
    "nameEn": "Nanjing Tech University",
    "ranking": {
      "domestic": 118,
      "lastUpdated": null,
      "qs": 1480,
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
    "website": "https://www.njtech.edu.cn"
  },
  {
    "address": "杭州市下沙高教園區學正街18號",
    "city": "杭州市",
    "contact": {
      "email": "admissions@zjut.edu.cn",
      "fax": null,
      "phone": "0571-88320114"
    },
    "district": "江干區",
    "founded": 1953,
    "images": null,
    "metadata": {
      "disciplines": ["化學工程與技術", "機械工程", "材料科學與工程", "電機工程", "計算機科學與技術", "環境科學與工程", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "浙江工業大學",
    "nameEn": "Zhejiang University of Technology",
    "ranking": {
      "domestic": 119,
      "lastUpdated": null,
      "qs": 1490,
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
    "website": "https://www.zjut.edu.cn"
  },
  {
    "address": "杭州市西湖區天目山路148號",
    "city": "杭州市",
    "contact": {
      "email": "admissions@zucc.edu.cn",
      "fax": null,
      "phone": "0571-88280088"
    },
    "district": "西湖區",
    "founded": 1999,
    "images": null,
    "metadata": {
      "disciplines": ["計算機科學與技術", "電子科學與技術", "信息與通信工程", "管理科學與工程", "工商管理", "外國語言文學", "設計學"]
    },
    "name": "浙江工商大學",
    "nameEn": "Zhejiang Gongshang University",
    "ranking": {
      "domestic": 120,
      "lastUpdated": null,
      "qs": 1500,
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
    "website": "https://www.zjgsu.edu.cn"
  },
  {
    "address": "廣州市海珠區新港中路135號",
    "city": "廣州市",
    "contact": {
      "email": "admissions@scnu.edu.cn",
      "fax": null,
      "phone": "020-85211098"
    },
    "district": "海珠區",
    "founded": 1933,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "外國語言文學", "歷史學", "哲學", "數學", "物理學", "化學", "生物學", "地理學", "計算機科學與技術", "管理科學與工程"]
    },
    "name": "華南師範大學",
    "nameEn": "South China Normal University",
    "ranking": {
      "domestic": 121,
      "lastUpdated": null,
      "qs": 1510,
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
    "website": "https://www.scnu.edu.cn"
  },
  {
    "address": "廣州市天河區五山路483號",
    "city": "廣州市",
    "contact": {
      "email": "admissions@scut.edu.cn",
      "fax": null,
      "phone": "020-87110737"
    },
    "district": "天河區",
    "founded": 1952,
    "images": null,
    "metadata": {
      "disciplines": ["機械工程", "材料科學與工程", "電機工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "化學工程與技術", "環境科學與工程", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "華南理工大學",
    "nameEn": "South China University of Technology",
    "ranking": {
      "domestic": 122,
      "lastUpdated": null,
      "qs": 1520,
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
    "website": "https://www.scut.edu.cn"
  },
  {
    "address": "廣州市番禺區大學城外環西路100號",
    "city": "廣州市",
    "contact": {
      "email": "admissions@gzhu.edu.cn",
      "fax": null,
      "phone": "020-39341008"
    },
    "district": "番禺區",
    "founded": 1927,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "中國語言文學", "外國語言文學", "歷史學", "哲學", "數學", "物理學", "化學", "計算機科學與技術", "管理科學與工程"]
    },
    "name": "廣州大學",
    "nameEn": "Guangzhou University",
    "ranking": {
      "domestic": 123,
      "lastUpdated": null,
      "qs": 1530,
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
    "website": "https://www.gzhu.edu.cn"
  },
  {
    "address": "深圳市南山區學苑大道1066號",
    "city": "深圳市",
    "contact": {
      "email": "admissions@sustech.edu.cn",
      "fax": null,
      "phone": "0755-88010500"
    },
    "district": "南山區",
    "founded": 2011,
    "images": null,
    "metadata": {
      "disciplines": ["計算機科學與技術", "電子科學與技術", "信息與通信工程", "材料科學與工程", "物理學", "化學", "生物學", "數學", "管理科學與工程"]
    },
    "name": "南方科技大學",
    "nameEn": "Southern University of Science and Technology",
    "ranking": {
      "domestic": 124,
      "lastUpdated": null,
      "qs": 1540,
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
    "website": "https://www.sustech.edu.cn"
  },
  {
    "address": "深圳市南山區西麗大學城學苑大道1088號",
    "city": "深圳市",
    "contact": {
      "email": "admissions@szu.edu.cn",
      "fax": null,
      "phone": "0755-26536114"
    },
    "district": "南山區",
    "founded": 1983,
    "images": null,
    "metadata": {
      "disciplines": ["計算機科學與技術", "電子科學與技術", "信息與通信工程", "機械工程", "材料科學與工程", "管理科學與工程", "工商管理", "經濟學", "法學", "中國語言文學", "外國語言文學"]
    },
    "name": "深圳大學",
    "nameEn": "Shenzhen University",
    "ranking": {
      "domestic": 125,
      "lastUpdated": null,
      "qs": 1550,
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
    "website": "https://www.szu.edu.cn"
  },
  {
    "address": "武漢市武昌區友誼大道368號",
    "city": "武漢市",
    "contact": {
      "email": "admissions@hust.edu.cn",
      "fax": null,
      "phone": "027-87542457"
    },
    "district": "武昌區",
    "founded": 1952,
    "images": null,
    "metadata": {
      "disciplines": ["機械工程", "電機工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "控制科學與工程", "材料科學與工程", "化學工程與技術", "環境科學與工程", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "華中科技大學",
    "nameEn": "Huazhong University of Science and Technology",
    "ranking": {
      "domestic": 126,
      "lastUpdated": null,
      "qs": 1560,
      "timesHigherEd": 158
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
    "website": "https://www.hust.edu.cn"
  },
  {
    "address": "武漢市洪山區珞獅路122號",
    "city": "武漢市",
    "contact": {
      "email": "admissions@ccnu.edu.cn",
      "fax": null,
      "phone": "027-67867666"
    },
    "district": "洪山區",
    "founded": 1951,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "外國語言文學", "歷史學", "哲學", "數學", "物理學", "化學", "生物學", "地理學", "計算機科學與技術"]
    },
    "name": "華中師範大學",
    "nameEn": "Central China Normal University",
    "ranking": {
      "domestic": 127,
      "lastUpdated": null,
      "qs": 1570,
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
    "website": "https://www.ccnu.edu.cn"
  },
  {
    "address": "武漢市洪山區珞喻路152號",
    "city": "武漢市",
    "contact": {
      "email": "admissions@whut.edu.cn",
      "fax": null,
      "phone": "027-87859017"
    },
    "district": "洪山區",
    "founded": 1898,
    "images": null,
    "metadata": {
      "disciplines": ["材料科學與工程", "機械工程", "船舶與海洋工程", "電機工程", "計算機科學與技術", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "武漢理工大學",
    "nameEn": "Wuhan University of Technology",
    "ranking": {
      "domestic": 128,
      "lastUpdated": null,
      "qs": 1580,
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
    "website": "https://www.whut.edu.cn"
  },
  {
    "address": "長沙市岳麓區麓山南路932號",
    "city": "長沙市",
    "contact": {
      "email": "admissions@csu.edu.cn",
      "fax": null,
      "phone": "0731-88876141"
    },
    "district": "岳麓區",
    "founded": 1914,
    "images": null,
    "metadata": {
      "disciplines": ["機械工程", "電機工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "土木工程", "交通運輸工程", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "中南大學",
    "nameEn": "Central South University",
    "ranking": {
      "domestic": 129,
      "lastUpdated": null,
      "qs": 1590,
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
    "website": "https://www.csu.edu.cn"
  },
  {
    "address": "長沙市雨花區新建西路158號",
    "city": "長沙市",
    "contact": {
      "email": "admissions@hnu.edu.cn",
      "fax": null,
      "phone": "0731-88822891"
    },
    "district": "雨花區",
    "founded": 976,
    "images": null,
    "metadata": {
      "disciplines": ["機械工程", "電機工程", "電子科學與技術", "計算機科學與技術", "土木工程", "管理科學與工程", "工商管理", "經濟學", "法學", "中國語言文學", "外國語言文學"]
    },
    "name": "湖南大學",
    "nameEn": "Hunan University",
    "ranking": {
      "domestic": 130,
      "lastUpdated": null,
      "qs": 1600,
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
    "website": "https://www.hnu.edu.cn"
  },
  {
    "address": "長沙市岳麓區岳麓大道569號",
    "city": "長沙市",
    "contact": {
      "email": "admissions@hunnu.edu.cn",
      "fax": null,
      "phone": "0731-88872222"
    },
    "district": "岳麓區",
    "founded": 1938,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "外國語言文學", "歷史學", "哲學", "數學", "物理學", "化學", "生物學", "地理學"]
    },
    "name": "湖南師範大學",
    "nameEn": "Hunan Normal University",
    "ranking": {
      "domestic": 131,
      "lastUpdated": null,
      "qs": 1610,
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
    "website": "https://www.hunnu.edu.cn"
  },
  {
    "address": "西安市雁塔區雁翔路99號",
    "city": "西安市",
    "contact": {
      "email": "admissions@xmu.edu.cn",
      "fax": null,
      "phone": "029-82667888"
    },
    "district": "雁塔區",
    "founded": 1922,
    "images": null,
    "metadata": {
      "disciplines": ["經濟學", "法學", "哲學", "中國語言文學", "外國語言文學", "歷史學", "數學", "物理學", "化學", "生物學", "計算機科學與技術", "管理科學與工程", "工商管理"]
    },
    "name": "西安交通大學",
    "nameEn": "Xi'an Jiaotong University",
    "ranking": {
      "domestic": 132,
      "lastUpdated": null,
      "qs": 1620,
      "timesHigherEd": 180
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
    "website": "https://www.xjtu.edu.cn"
  },
  {
    "address": "西安市碑林區友誼西路127號",
    "city": "西安市",
    "contact": {
      "email": "admissions@nwpu.edu.cn",
      "fax": null,
      "phone": "029-88460206"
    },
    "district": "碑林區",
    "founded": 1938,
    "images": null,
    "metadata": {
      "disciplines": ["航空宇航科學與技術", "機械工程", "材料科學與工程", "電機工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "管理科學與工程", "數學", "物理學"]
    },
    "name": "西北工業大學",
    "nameEn": "Northwestern Polytechnical University",
    "ranking": {
      "domestic": 133,
      "lastUpdated": null,
      "qs": 1630,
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
    "website": "https://www.nwpu.edu.cn"
  },
  {
    "address": "西安市雁塔區太白南路2號",
    "city": "西安市",
    "contact": {
      "email": "admissions@nwu.edu.cn",
      "fax": null,
      "phone": "029-88308087"
    },
    "district": "雁塔區",
    "founded": 1902,
    "images": null,
    "metadata": {
      "disciplines": ["中國語言文學", "外國語言文學", "歷史學", "哲學", "數學", "物理學", "化學", "生物學", "地理學", "計算機科學與技術", "管理科學與工程"]
    },
    "name": "西北大學",
    "nameEn": "Northwest University",
    "ranking": {
      "domestic": 134,
      "lastUpdated": null,
      "qs": 1640,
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
    "website": "https://www.nwu.edu.cn"
  },
  {
    "address": "西安市長安區學府大街1號",
    "city": "西安市",
    "contact": {
      "email": "admissions@xnu.edu.cn",
      "fax": null,
      "phone": "029-81556000"
    },
    "district": "長安區",
    "founded": 1944,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "外國語言文學", "歷史學", "數學", "物理學", "化學", "生物學", "計算機科學與技術"]
    },
    "name": "陝西師範大學",
    "nameEn": "Shaanxi Normal University",
    "ranking": {
      "domestic": 135,
      "lastUpdated": null,
      "qs": 1650,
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
    "website": "https://www.snnu.edu.cn"
  },
  {
    "address": "成都市武侯區一環路南一段24號",
    "city": "成都市",
    "contact": {
      "email": "admissions@scu.edu.cn",
      "fax": null,
      "phone": "028-85404008"
    },
    "district": "武侯區",
    "founded": 1896,
    "images": null,
    "metadata": {
      "disciplines": ["臨床醫學", "基礎醫學", "口腔醫學", "藥學", "化學", "材料科學與工程", "機械工程", "電機工程", "計算機科學與技術", "管理科學與工程", "工商管理"]
    },
    "name": "四川大學",
    "nameEn": "Sichuan University",
    "ranking": {
      "domestic": 136,
      "lastUpdated": null,
      "qs": 1660,
      "timesHigherEd": 150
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
    "website": "https://www.scu.edu.cn"
  },
  {
    "address": "成都市高新區西源大道2006號",
    "city": "成都市",
    "contact": {
      "email": "admissions@uestc.edu.cn",
      "fax": null,
      "phone": "028-61831188"
    },
    "district": "高新區",
    "founded": 1956,
    "images": null,
    "metadata": {
      "disciplines": ["電子科學與技術", "信息與通信工程", "計算機科學與技術", "控制科學與工程", "機械工程", "管理科學與工程", "數學", "物理學"]
    },
    "name": "電子科技大學",
    "nameEn": "University of Electronic Science and Technology of China",
    "ranking": {
      "domestic": 137,
      "lastUpdated": null,
      "qs": 1670,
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
    "website": "https://www.uestc.edu.cn"
  },
  {
    "address": "成都市郫都區紅光鎮紅光大道999號",
    "city": "成都市",
    "contact": {
      "email": "admissions@swjtu.edu.cn",
      "fax": null,
      "phone": "028-87600114"
    },
    "district": "郫都區",
    "founded": 1896,
    "images": null,
    "metadata": {
      "disciplines": ["交通運輸工程", "土木工程", "機械工程", "電機工程", "電子科學與技術", "計算機科學與技術", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "西南交通大學",
    "nameEn": "Southwest Jiaotong University",
    "ranking": {
      "domestic": 138,
      "lastUpdated": null,
      "qs": 1680,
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
    "website": "https://www.swjtu.edu.cn"
  },
  {
    "address": "成都市雙流區川大路二段1號",
    "city": "成都市",
    "contact": {
      "email": "admissions@swpu.edu.cn",
      "fax": null,
      "phone": "028-83032224"
    },
    "district": "雙流區",
    "founded": 1958,
    "images": null,
    "metadata": {
      "disciplines": ["石油與天然氣工程", "化學工程與技術", "機械工程", "材料科學與工程", "計算機科學與技術", "管理科學與工程", "數學", "物理學"]
    },
    "name": "西南石油大學",
    "nameEn": "Southwest Petroleum University",
    "ranking": {
      "domestic": 139,
      "lastUpdated": null,
      "qs": 1690,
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
    "website": "https://www.swpu.edu.cn"
  },
  {
    "address": "重慶市沙坪壩區沙正街174號",
    "city": "重慶市",
    "contact": {
      "email": "admissions@cqu.edu.cn",
      "fax": null,
      "phone": "023-65102371"
    },
    "district": "沙坪壩區",
    "founded": 1929,
    "images": null,
    "metadata": {
      "disciplines": ["機械工程", "電機工程", "電子科學與技術", "信息與通信工程", "計算機科學與技術", "土木工程", "管理科學與工程", "工商管理", "數學", "物理學"]
    },
    "name": "重慶大學",
    "nameEn": "Chongqing University",
    "ranking": {
      "domestic": 140,
      "lastUpdated": null,
      "qs": 1700,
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
    "website": "https://www.cqu.edu.cn"
  },
  {
    "address": "重慶市北碚區天生路2號",
    "city": "重慶市",
    "contact": {
      "email": "admissions@swu.edu.cn",
      "fax": null,
      "phone": "023-68252500"
    },
    "district": "北碚區",
    "founded": 1906,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "心理學", "中國語言文學", "外國語言文學", "歷史學", "數學", "物理學", "化學", "生物學", "地理學", "計算機科學與技術"]
    },
    "name": "西南大學",
    "nameEn": "Southwest University",
    "ranking": {
      "domestic": 141,
      "lastUpdated": null,
      "qs": 1710,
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
    "website": "https://www.swu.edu.cn"
  },
  {
    "address": "昆明市呈貢區大學城東外環南路",
    "city": "昆明市",
    "contact": {
      "email": "admissions@ynu.edu.cn",
      "fax": null,
      "phone": "0871-65032173"
    },
    "district": "呈貢區",
    "founded": 1922,
    "images": null,
    "metadata": {
      "disciplines": ["中國語言文學", "外國語言文學", "歷史學", "哲學", "數學", "物理學", "化學", "生物學", "地理學", "計算機科學與技術", "管理科學與工程"]
    },
    "name": "雲南大學",
    "nameEn": "Yunnan University",
    "ranking": {
      "domestic": 142,
      "lastUpdated": null,
      "qs": 1720,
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
    "website": "https://www.ynu.edu.cn"
  },
  {
    "address": "南寧市西鄉塘區大學東路100號",
    "city": "南寧市",
    "contact": {
      "email": "admissions@gxu.edu.cn",
      "fax": null,
      "phone": "0771-3232114"
    },
    "district": "西鄉塘區",
    "founded": 1928,
    "images": null,
    "metadata": {
      "disciplines": ["中國語言文學", "外國語言文學", "歷史學", "數學", "物理學", "化學", "生物學", "計算機科學與技術", "管理科學與工程", "工商管理"]
    },
    "name": "廣西大學",
    "nameEn": "Guangxi University",
    "ranking": {
      "domestic": 143,
      "lastUpdated": null,
      "qs": 1730,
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
    "website": "https://www.gxu.edu.cn"
  }
]
        """.trimIndent()
        
        val jsonArray = JSONArray(universitiesJson)
        val totalCount = jsonArray.length()
        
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
                
                if (!querySnapshot.isEmpty) {
                    Log.d(TAG, "   ⏭️  已存在，跳過")
                    skippedCount++
                } else {
                    // 導入到 Firebase
                    val data = jsonToMap(university)
                    firestore.collection("universities")
                        .add(data)
                        .await()
                    
                    Log.d(TAG, "   ✅ 導入成功")
                    successCount++
                    
                    // 避免過快請求
                    delay(100)
                }
            } catch (e: Exception) {
                Log.e(TAG, "   ❌ 導入失敗: ${e.message}", e)
                failureCount++
            }
            
            Log.d(TAG, "----------------------------------------")
        }
        
        val endTime = System.currentTimeMillis()
        val durationMs = endTime - startTime
        
        Log.d(TAG, "========================================")
        Log.d(TAG, "第 7 批導入完成！")
        Log.d(TAG, "✅ 成功: $successCount")
        Log.d(TAG, "❌ 失敗: $failureCount")
        Log.d(TAG, "⏭️  跳過: $skippedCount")
        Log.d(TAG, "📊 總計: $totalCount")
        Log.d(TAG, "⏱️  耗時: ${durationMs / 1000.0} 秒")
        Log.d(TAG, "========================================")
        
        ImportResult(
            successCount = successCount,
            failureCount = failureCount,
            skippedCount = skippedCount,
            totalCount = totalCount,
            durationMs = durationMs
        )
    }
    
    /**
     * 將 JSONObject 轉換為 Map
     */
    private fun jsonToMap(json: JSONObject): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()
        val keys = json.keys()
        
        while (keys.hasNext()) {
            val key = keys.next()
            var value = json.get(key)
            
            value = when (value) {
                is JSONObject -> jsonToMap(value)
                is JSONArray -> jsonArrayToList(value)
                JSONObject.NULL -> null
                else -> value
            }
            
            map[key] = value
        }
        
        return map
    }
    
    /**
     * 將 JSONArray 轉換為 List
     */
    private fun jsonArrayToList(array: JSONArray): List<Any?> {
        val list = mutableListOf<Any?>()
        
        for (i in 0 until array.length()) {
            var value = array.get(i)
            
            value = when (value) {
                is JSONObject -> jsonToMap(value)
                is JSONArray -> jsonArrayToList(value)
                JSONObject.NULL -> null
                else -> value
            }
            
            list.add(value)
        }
        
        return list
    }
}

