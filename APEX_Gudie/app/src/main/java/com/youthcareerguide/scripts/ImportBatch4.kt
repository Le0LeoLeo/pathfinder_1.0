package com.youthcareerguide.scripts

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

/**
 * 導入第 4 批大學資料（台灣大學 + 中國大陸頂尖大學，共 35 所）
 * 包含：
 * - 台灣大學（排名 44-68）：華夏科技大學、健行科技大學、中台科技大學、長榮大學、
 *   義守大學、真理大學、元智大學、國立屏東科技大學、靜宜大學、朝陽科技大學、
 *   國立中正大學、輔英科技大學、大同大學、國立台灣科技大學等，共 25 所
 * - 中國大陸頂尖大學（排名 1-10）：清華大學、北京大學、同濟大學、上海交通大學、
 *   復旦大學、浙江大學、南京大學、武漢大學、華南理工大學、西安交通大學，共 10 所
 * 
 * 執行方式：
 * 1. 在 Android 應用中調用 importBatch4()
 * 2. 或在測試環境中運行
 */
class ImportBatch4 {
    
    private val firestore = FirebaseFirestore.getInstance()
    private val TAG = "ImportBatch4"
    
    /**
     * 第 4 批大學資料（JSON 格式）
     */
    private val batch4Data = """
[
  {
    "address": "新北市樹林區樹人路59號",
    "city": "新北市",
    "contact": {
      "email": "admissions@hust.edu.tw",
      "fax": null,
      "phone": "+886-2-2682-1888"
    },
    "district": "樹林區",
    "founded": 1965,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "計算機科學與技術", "設計學", "人文學科"]
    },
    "name": "華夏科技大學",
    "nameEn": "Hwa Hsia University of Technology",
    "ranking": {
      "domestic": 44,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.hust.edu.tw"
  },
  {
    "address": "桃園市蘆竹區南崁路一段83號",
    "city": "桃園市",
    "contact": {
      "email": "admissions@kust.edu.tw",
      "fax": null,
      "phone": "+886-3-341-2500"
    },
    "district": "蘆竹區",
    "founded": 1969,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學"]
    },
    "name": "健行科技大學",
    "nameEn": "Chien Hsin University of Science and Technology",
    "ranking": {
      "domestic": 45,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.uch.edu.tw"
  },
  {
    "address": "台中市烏日區三榮路60號",
    "city": "台中市",
    "contact": {
      "email": "admissions@ctust.edu.tw",
      "fax": null,
      "phone": "+886-4-2332-3000"
    },
    "district": "烏日區",
    "founded": 1966,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學"]
    },
    "name": "中台科技大學",
    "nameEn": "Central Taiwan University of Science and Technology",
    "ranking": {
      "domestic": 46,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.ctust.edu.tw"
  },
  {
    "address": "桃園市平鎮區育龍路100號",
    "city": "桃園市",
    "contact": {
      "email": "admissions@chu.edu.tw",
      "fax": null,
      "phone": "+886-3-457-8111"
    },
    "district": "平鎮區",
    "founded": 1966,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學", "人文學科"]
    },
    "name": "長榮大學",
    "nameEn": "Chang Jung Christian University",
    "ranking": {
      "domestic": 47,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.cjcu.edu.tw"
  },
  {
    "address": "台南市歸仁區長大路1號",
    "city": "台南市",
    "contact": {
      "email": "admissions@ctu.edu.tw",
      "fax": null,
      "phone": "+886-6-287-5151"
    },
    "district": "歸仁區",
    "founded": 1965,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "人文學科"]
    },
    "name": "長榮科技大學",
    "nameEn": "Tainan University of Technology",
    "ranking": {
      "domestic": 48,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.ctu.edu.tw"
  },
  {
    "address": "高雄市鳥松區澄清路840號",
    "city": "高雄市",
    "contact": {
      "email": "admissions@isu.edu.tw",
      "fax": null,
      "phone": "+886-7-657-7711"
    },
    "district": "鳥松區",
    "founded": 1989,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "旅遊管理", "設計學", "社會科學", "人文學科"]
    },
    "name": "義守大學",
    "nameEn": "I-Shou University",
    "ranking": {
      "domestic": 49,
      "lastUpdated": null,
      "qs": 701,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.isu.edu.tw"
  },
  {
    "address": "新北市淡水區淡金路五段101號",
    "city": "新北市",
    "contact": {
      "email": "admissions@au.edu.tw",
      "fax": null,
      "phone": "+886-2-2621-2121"
    },
    "district": "淡水區",
    "founded": 1967,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "設計學", "傳播學", "社會科學", "人文學科"]
    },
    "name": "真理大學",
    "nameEn": "Aletheia University",
    "ranking": {
      "domestic": 50,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.au.edu.tw"
  },
  {
    "address": "桃園市中壢區志廣路55號",
    "city": "桃園市",
    "contact": {
      "email": "admissions@ydu.edu.tw",
      "fax": null,
      "phone": "+886-3-458-1196"
    },
    "district": "中壢區",
    "founded": 1966,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學"]
    },
    "name": "元智大學",
    "nameEn": "Yuan Ze University",
    "ranking": {
      "domestic": 51,
      "lastUpdated": null,
      "qs": 651,
      "timesHigherEd": 601
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.yzu.edu.tw"
  },
  {
    "address": "屏東市林森路1號",
    "city": "屏東市",
    "contact": {
      "email": "admissions@npust.edu.tw",
      "fax": null,
      "phone": "+886-8-770-3202"
    },
    "district": "屏東市",
    "founded": 1924,
    "images": null,
    "metadata": {
      "disciplines": ["農業科學", "工程學", "工商管理", "自然科學", "社會科學"]
    },
    "name": "國立屏東科技大學",
    "nameEn": "National Pingtung University of Science and Technology",
    "ranking": {
      "domestic": 52,
      "lastUpdated": null,
      "qs": 801,
      "timesHigherEd": 801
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
    "website": "https://www.npust.edu.tw"
  },
  {
    "address": "台中市北區三民路三段129號",
    "city": "台中市",
    "contact": {
      "email": "admissions@pu.edu.tw",
      "fax": null,
      "phone": "+886-4-2632-8001"
    },
    "district": "北區",
    "founded": 1958,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "設計學", "傳播學", "社會科學", "人文學科"]
    },
    "name": "靜宜大學",
    "nameEn": "Providence University",
    "ranking": {
      "domestic": 53,
      "lastUpdated": null,
      "qs": 801,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.pu.edu.tw"
  },
  {
    "address": "台中市南區建國北路一段110號",
    "city": "台中市",
    "contact": {
      "email": "admissions@chc.edu.tw",
      "fax": null,
      "phone": "+886-4-2473-0022"
    },
    "district": "南區",
    "founded": 1960,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "設計學", "傳播學", "社會科學", "人文學科"]
    },
    "name": "朝陽科技大學",
    "nameEn": "Chaoyang University of Technology",
    "ranking": {
      "domestic": 54,
      "lastUpdated": null,
      "qs": 701,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.cyut.edu.tw"
  },
  {
    "address": "嘉義縣民雄鄉大學路一段168號",
    "city": "嘉義縣",
    "contact": {
      "email": "admissions@nknu.edu.tw",
      "fax": null,
      "phone": "+886-5-213-3111"
    },
    "district": "民雄鄉",
    "founded": 1967,
    "images": null,
    "metadata": {
      "disciplines": ["教育學", "人文學科", "社會科學", "自然科學", "藝術學"]
    },
    "name": "國立中正大學",
    "nameEn": "National Chung Cheng University",
    "ranking": {
      "domestic": 55,
      "lastUpdated": null,
      "qs": 611,
      "timesHigherEd": 601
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
    "website": "https://www.ccu.edu.tw"
  },
  {
    "address": "高雄市三民區覺民路405號",
    "city": "高雄市",
    "contact": {
      "email": "admissions@fooyin.edu.tw",
      "fax": null,
      "phone": "+886-7-781-1151"
    },
    "district": "三民區",
    "founded": 1958,
    "images": null,
    "metadata": {
      "disciplines": ["護理學", "健康科學", "工商管理", "社會科學", "人文學科"]
    },
    "name": "輔英科技大學",
    "nameEn": "Fooyin University",
    "ranking": {
      "domestic": 56,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.fy.edu.tw"
  },
  {
    "address": "台北市中山區大直街70號",
    "city": "台北市",
    "contact": {
      "email": "admissions@ttu.edu.tw",
      "fax": null,
      "phone": "+886-2-2533-2255"
    },
    "district": "中山區",
    "founded": 1965,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "設計學", "傳播學", "社會科學", "人文學科"]
    },
    "name": "大同大學",
    "nameEn": "Tatung University",
    "ranking": {
      "domestic": 57,
      "lastUpdated": null,
      "qs": 801,
      "timesHigherEd": 801
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.ttu.edu.tw"
  },
  {
    "address": "台南市麻豆區南勢里20號",
    "city": "台南市",
    "contact": {
      "email": "admissions@nkut.edu.tw",
      "fax": null,
      "phone": "+886-6-570-3121"
    },
    "district": "麻豆區",
    "founded": 1969,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學"]
    },
    "name": "南榮科技大學",
    "nameEn": "Nan Jeon University of Science and Technology",
    "ranking": {
      "domestic": 58,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.nju.edu.tw"
  },
  {
    "address": "新北市板橋區文化路一段313號",
    "city": "新北市",
    "contact": {
      "email": "admissions@ntut.edu.tw",
      "fax": null,
      "phone": "+886-2-2257-5171"
    },
    "district": "板橋區",
    "founded": 1965,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "人文學科"]
    },
    "name": "國立台灣科技大學",
    "nameEn": "National Taiwan University of Science and Technology",
    "ranking": {
      "domestic": 59,
      "lastUpdated": null,
      "qs": 401,
      "timesHigherEd": 401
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
    "website": "https://www.ntust.edu.tw"
  },
  {
    "address": "桃園市中壢區中園路二段501號",
    "city": "桃園市",
    "contact": {
      "email": "admissions@vanung.edu.tw",
      "fax": null,
      "phone": "+886-3-451-5811"
    },
    "district": "中壢區",
    "founded": 1972,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學"]
    },
    "name": "萬能科技大學",
    "nameEn": "Vanung University",
    "ranking": {
      "domestic": 60,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.vnu.edu.tw"
  },
  {
    "address": "台中市西屯區台灣大道四段999號",
    "city": "台中市",
    "contact": {
      "email": "admissions@hcust.edu.tw",
      "fax": null,
      "phone": "+886-4-2451-7250"
    },
    "district": "西屯區",
    "founded": 1965,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學"]
    },
    "name": "弘光科技大學",
    "nameEn": "Hungkuang University",
    "ranking": {
      "domestic": 61,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.hk.edu.tw"
  },
  {
    "address": "台北市中山區民權東路三段37號",
    "city": "台北市",
    "contact": {
      "email": "admissions@takming.edu.tw",
      "fax": null,
      "phone": "+886-2-2658-5801"
    },
    "district": "中山區",
    "founded": 1965,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "設計學", "計算機科學與技術", "社會科學", "人文學科"]
    },
    "name": "德明財經科技大學",
    "nameEn": "Takming University of Science and Technology",
    "ranking": {
      "domestic": 62,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.takming.edu.tw"
  },
  {
    "address": "新北市新店區寶橋路235號",
    "city": "新北市",
    "contact": {
      "email": "admissions@just.edu.tw",
      "fax": null,
      "phone": "+886-2-8212-2000"
    },
    "district": "新店區",
    "founded": 1960,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學"]
    },
    "name": "景文科技大學",
    "nameEn": "Jinwen University of Science and Technology",
    "ranking": {
      "domestic": 63,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.just.edu.tw"
  },
  {
    "address": "高雄市三民區民族一路900號",
    "city": "高雄市",
    "contact": {
      "email": "admissions@oist.edu.tw",
      "fax": null,
      "phone": "+886-7-615-8000"
    },
    "district": "三民區",
    "founded": 1966,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學"]
    },
    "name": "正修科技大學",
    "nameEn": "Cheng Shiu University",
    "ranking": {
      "domestic": 64,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.csu.edu.tw"
  },
  {
    "address": "台中市霧峰區吉峰東路168號",
    "city": "台中市",
    "contact": {
      "email": "admissions@ocu.edu.tw",
      "fax": null,
      "phone": "+886-4-2332-3456"
    },
    "district": "霧峰區",
    "founded": 1990,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學"]
    },
    "name": "僑光科技大學",
    "nameEn": "Overseas Chinese University",
    "ranking": {
      "domestic": 65,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.ocu.edu.tw"
  },
  {
    "address": "台北市中正區貴陽街一段56號",
    "city": "台北市",
    "contact": {
      "email": "admissions@ntus.edu.tw",
      "fax": null,
      "phone": "+886-2-2322-2200"
    },
    "district": "中正區",
    "founded": 1947,
    "images": null,
    "metadata": {
      "disciplines": ["體育學", "運動科學", "教育學", "社會科學", "人文學科"]
    },
    "name": "國立台灣體育運動大學",
    "nameEn": "National Taiwan Sport University",
    "ranking": {
      "domestic": 66,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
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
    "website": "https://www.ntus.edu.tw"
  },
  {
    "address": "台北市松山區健康路260號",
    "city": "台北市",
    "contact": {
      "email": "admissions@must.edu.tw",
      "fax": null,
      "phone": "+886-2-2766-3100"
    },
    "district": "松山區",
    "founded": 1965,
    "images": null,
    "metadata": {
      "disciplines": ["工商管理", "設計學", "傳播學", "社會科學", "人文學科"]
    },
    "name": "明志科技大學",
    "nameEn": "Ming Chi University of Technology",
    "ranking": {
      "domestic": 67,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.mcut.edu.tw"
  },
  {
    "address": "高雄市楠梓區高雄大學路700號",
    "city": "高雄市",
    "contact": {
      "email": "admissions@kau.edu.tw",
      "fax": null,
      "phone": "+886-7-591-9000"
    },
    "district": "楠梓區",
    "founded": 2000,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "工商管理", "社會科學", "人文學科", "計算機科學與技術"]
    },
    "name": "高雄應用科技大學",
    "nameEn": "Kao Yuan University",
    "ranking": {
      "domestic": 68,
      "lastUpdated": null,
      "qs": 901,
      "timesHigherEd": 1001
    },
    "statistics": null,
    "tuition": {
      "graduate": {
        "currency": "TWD",
        "perSemester": 60000,
        "perYear": 120000
      },
      "undergraduate": {
        "currency": "TWD",
        "perSemester": 55000,
        "perYear": 110000
      }
    },
    "type": "PRIVATE",
    "website": "https://www.kyu.edu.tw"
  },
  {
    "address": "北京市海淀區清華園1號",
    "city": "北京市",
    "contact": {
      "email": "admissions@tsinghua.edu.cn",
      "fax": null,
      "phone": "+86-10-6278-3114"
    },
    "district": "海淀區",
    "founded": 1911,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "自然科學", "計算機科學與技術", "工商管理", "社會科學", "人文學科", "醫學", "法學"]
    },
    "name": "清華大學",
    "nameEn": "Tsinghua University",
    "ranking": {
      "domestic": 1,
      "lastUpdated": null,
      "qs": 25,
      "timesHigherEd": 12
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
    "website": "https://www.tsinghua.edu.cn"
  },
  {
    "address": "北京市海淀區雙清路30號",
    "city": "北京市",
    "contact": {
      "email": "admissions@pku.edu.cn",
      "fax": null,
      "phone": "+86-10-6275-1401"
    },
    "district": "海淀區",
    "founded": 1898,
    "images": null,
    "metadata": {
      "disciplines": ["人文學科", "社會科學", "自然科學", "醫學", "法學", "工商管理", "計算機科學與技術"]
    },
    "name": "北京大學",
    "nameEn": "Peking University",
    "ranking": {
      "domestic": 2,
      "lastUpdated": null,
      "qs": 17,
      "timesHigherEd": 14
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
    "website": "https://www.pku.edu.cn"
  },
  {
    "address": "上海市楊浦區四平路1239號",
    "city": "上海市",
    "contact": {
      "email": "admissions@tongji.edu.cn",
      "fax": null,
      "phone": "+86-21-6598-2266"
    },
    "district": "楊浦區",
    "founded": 1907,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "建築學", "自然科學", "工商管理", "計算機科學與技術", "醫學"]
    },
    "name": "同濟大學",
    "nameEn": "Tongji University",
    "ranking": {
      "domestic": 3,
      "lastUpdated": null,
      "qs": 212,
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
    "website": "https://www.tongji.edu.cn"
  },
  {
    "address": "上海市閔行區東川路800號",
    "city": "上海市",
    "contact": {
      "email": "admissions@sjtu.edu.cn",
      "fax": null,
      "phone": "+86-21-3420-6045"
    },
    "district": "閔行區",
    "founded": 1896,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "醫學", "自然科學", "工商管理", "計算機科學與技術", "社會科學"]
    },
    "name": "上海交通大學",
    "nameEn": "Shanghai Jiao Tong University",
    "ranking": {
      "domestic": 4,
      "lastUpdated": null,
      "qs": 47,
      "timesHigherEd": 43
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
    "website": "https://www.sjtu.edu.cn"
  },
  {
    "address": "上海市楊浦區復旦路220號",
    "city": "上海市",
    "contact": {
      "email": "admissions@fudan.edu.cn",
      "fax": null,
      "phone": "+86-21-6564-2222"
    },
    "district": "楊浦區",
    "founded": 1905,
    "images": null,
    "metadata": {
      "disciplines": ["人文學科", "社會科學", "自然科學", "醫學", "工商管理", "計算機科學與技術"]
    },
    "name": "復旦大學",
    "nameEn": "Fudan University",
    "ranking": {
      "domestic": 5,
      "lastUpdated": null,
      "qs": 44,
      "timesHigherEd": 50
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
    "website": "https://www.fudan.edu.cn"
  },
  {
    "address": "杭州市西湖區余杭塘路866號",
    "city": "杭州市",
    "contact": {
      "email": "admissions@zju.edu.cn",
      "fax": null,
      "phone": "+86-571-8795-1222"
    },
    "district": "西湖區",
    "founded": 1897,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "自然科學", "醫學", "工商管理", "計算機科學與技術", "社會科學", "人文學科"]
    },
    "name": "浙江大學",
    "nameEn": "Zhejiang University",
    "ranking": {
      "domestic": 6,
      "lastUpdated": null,
      "qs": 47,
      "timesHigherEd": 55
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
    "website": "https://www.zju.edu.cn"
  },
  {
    "address": "南京市鼓樓區漢口路22號",
    "city": "南京市",
    "contact": {
      "email": "admissions@nju.edu.cn",
      "fax": null,
      "phone": "+86-25-8359-3186"
    },
    "district": "鼓樓區",
    "founded": 1902,
    "images": null,
    "metadata": {
      "disciplines": ["自然科學", "人文學科", "社會科學", "工程學", "計算機科學與技術", "醫學"]
    },
    "name": "南京大學",
    "nameEn": "Nanjing University",
    "ranking": {
      "domestic": 7,
      "lastUpdated": null,
      "qs": 141,
      "timesHigherEd": 95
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
    "website": "https://www.nju.edu.cn"
  },
  {
    "address": "武漢市武昌區珞珈山",
    "city": "武漢市",
    "contact": {
      "email": "admissions@whu.edu.cn",
      "fax": null,
      "phone": "+86-27-6875-4231"
    },
    "district": "武昌區",
    "founded": 1893,
    "images": null,
    "metadata": {
      "disciplines": ["人文學科", "社會科學", "自然科學", "工程學", "計算機科學與技術", "醫學"]
    },
    "name": "武漢大學",
    "nameEn": "Wuhan University",
    "ranking": {
      "domestic": 8,
      "lastUpdated": null,
      "qs": 194,
      "timesHigherEd": 164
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
    "website": "https://www.whu.edu.cn"
  },
  {
    "address": "廣州市海珠區新港西路135號",
    "city": "廣州市",
    "contact": {
      "email": "admissions@scut.edu.cn",
      "fax": null,
      "phone": "+86-20-8711-0000"
    },
    "district": "海珠區",
    "founded": 1952,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "自然科學", "計算機科學與技術", "工商管理", "設計學", "建築學"]
    },
    "name": "華南理工大學",
    "nameEn": "South China University of Technology",
    "ranking": {
      "domestic": 9,
      "lastUpdated": null,
      "qs": 217,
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
    "website": "https://www.scut.edu.cn"
  },
  {
    "address": "西安市雁塔區咸寧西路28號",
    "city": "西安市",
    "contact": {
      "email": "admissions@xjtu.edu.cn",
      "fax": null,
      "phone": "+86-29-8266-8888"
    },
    "district": "雁塔區",
    "founded": 1896,
    "images": null,
    "metadata": {
      "disciplines": ["工程學", "自然科學", "計算機科學與技術", "醫學", "工商管理", "社會科學"]
    },
    "name": "西安交通大學",
    "nameEn": "Xi'an Jiaotong University",
    "ranking": {
      "domestic": 10,
      "lastUpdated": null,
      "qs": 247,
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
    "website": "https://www.xjtu.edu.cn"
  }
]
    """.trimIndent()
    
    /**
     * 導入結果
     */
    data class ImportResult(
        val successCount: Int,
        val failureCount: Int,
        val skippedCount: Int,
        val totalCount: Int,
        val duration: Long,
        val errors: List<String> = emptyList()
    )
    
    /**
     * 執行導入
     */
    suspend fun importBatch4(): ImportResult {
        val startTime = System.currentTimeMillis()
        var successCount = 0
        var failureCount = 0
        var skippedCount = 0
        val errors = mutableListOf<String>()
        
        try {
            Log.d(TAG, "========================================")
            Log.d(TAG, "🚀 開始導入第 4 批大學資料")
            Log.d(TAG, "========================================")
            
            // 解析 JSON
            val jsonArray = JSONArray(batch4Data)
            val totalCount = jsonArray.length()
            
            Log.d(TAG, "📊 總共需要導入 $totalCount 所大學")
            Log.d(TAG, "----------------------------------------")
            
            // 逐一處理每所大學
            for (i in 0 until jsonArray.length()) {
                try {
                    val university = jsonArray.getJSONObject(i)
                    val name = university.getString("name")
                    val nameEn = university.getString("nameEn")
                    
                    Log.d(TAG, "📍 處理第 ${i + 1}/$totalCount 所：$name ($nameEn)")
                    
                    // 檢查是否已存在
                    val querySnapshot = firestore.collection("universities")
                        .whereEqualTo("name", name)
                        .get()
                        .await()
                    
                    if (!querySnapshot.isEmpty) {
                        Log.d(TAG, "⏭️  跳過：$name 已存在")
                        skippedCount++
                        continue
                    }
                    
                    // 轉換為 Firestore Map
                    val data = jsonToMap(university)
                    
                    // 寫入 Firestore
                    firestore.collection("universities")
                        .add(data)
                        .await()
                    
                    successCount++
                    Log.d(TAG, "✅ 成功：$name")
                    
                    // 延遲以避免超過配額
                    delay(100)
                    
                } catch (e: Exception) {
                    failureCount++
                    val errorMsg = "處理第 ${i + 1} 所大學時發生錯誤: ${e.message}"
                    errors.add(errorMsg)
                    Log.e(TAG, "❌ $errorMsg", e)
                }
            }
            
            val duration = (System.currentTimeMillis() - startTime) / 1000
            
            Log.d(TAG, "========================================")
            Log.d(TAG, "🎉 導入完成！")
            Log.d(TAG, "   ✅ 成功: $successCount 所")
            Log.d(TAG, "   ❌ 失敗: $failureCount 所")
            Log.d(TAG, "   ⏭️  跳過: $skippedCount 所")
            Log.d(TAG, "   📊 總計: $totalCount 所")
            Log.d(TAG, "   ⏱️  耗時: $duration 秒")
            Log.d(TAG, "========================================")
            
            return ImportResult(
                successCount = successCount,
                failureCount = failureCount,
                skippedCount = skippedCount,
                totalCount = totalCount,
                duration = duration,
                errors = errors
            )
            
        } catch (e: Exception) {
            val duration = (System.currentTimeMillis() - startTime) / 1000
            val errorMsg = "導入第 4 批資料時發生嚴重錯誤: ${e.message}"
            errors.add(errorMsg)
            Log.e(TAG, errorMsg, e)
            
            return ImportResult(
                successCount = successCount,
                failureCount = failureCount + 1,
                skippedCount = skippedCount,
                totalCount = 0,
                duration = duration,
                errors = errors
            )
        }
    }
    
    /**
     * 將 JSONObject 轉換為 Map（支持嵌套）
     */
    private fun jsonToMap(json: JSONObject): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()
        val keys = json.keys()
        
        while (keys.hasNext()) {
            val key = keys.next()
            val value = json.get(key)
            
            map[key] = when (value) {
                is JSONObject -> jsonToMap(value)
                is JSONArray -> jsonArrayToList(value)
                JSONObject.NULL -> null
                else -> value
            }
        }
        
        return map
    }
    
    /**
     * 將 JSONArray 轉換為 List
     */
    private fun jsonArrayToList(array: JSONArray): List<Any?> {
        val list = mutableListOf<Any?>()
        
        for (i in 0 until array.length()) {
            val value = array.get(i)
            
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

