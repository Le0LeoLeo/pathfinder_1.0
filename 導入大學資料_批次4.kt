package com.youthcareerguide.app.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * 批次 4：台灣與中國大陸頂尖大學（德明財經科技大學到北京理工大學）
 * 包含 17 所大學
 */
suspend fun importUniversitiesBatch4(db: FirebaseFirestore): Result<Int> {
    return try {
        var count = 0
        val batch = db.batch()
        
        // 台灣大學（續）
        val takming = hashMapOf(
            "name" to "德明財經科技大學",
            "nameEn" to "Takming University of Science and Technology",
            "type" to "PRIVATE",
            "address" to "台北市中山區民權東路三段37號",
            "city" to "台北市",
            "district" to "中山區",
            "founded" to 1965,
            "website" to "https://www.takming.edu.tw",
            "contact" to hashMapOf(
                "phone" to "+886-2-2658-5801",
                "email" to "admissions@takming.edu.tw"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 110000,
                    "perSemester" to 55000
                ),
                "graduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 120000,
                    "perSemester" to 60000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 62,
                "qs" to 901,
                "timesHigherEd" to 1001
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工商管理", "設計學", "計算機科學與技術", "社會科學", "人文學科")
            )
        )
        batch.set(db.collection("universities").document(), takming)
        count++

        val jinwen = hashMapOf(
            "name" to "景文科技大學",
            "nameEn" to "Jinwen University of Science and Technology",
            "type" to "PRIVATE",
            "address" to "新北市新店區寶橋路235號",
            "city" to "新北市",
            "district" to "新店區",
            "founded" to 1960,
            "website" to "https://www.just.edu.tw",
            "contact" to hashMapOf(
                "phone" to "+886-2-8212-2000",
                "email" to "admissions@just.edu.tw"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 110000,
                    "perSemester" to 55000
                ),
                "graduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 120000,
                    "perSemester" to 60000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 63,
                "qs" to 901,
                "timesHigherEd" to 1001
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學")
            )
        )
        batch.set(db.collection("universities").document(), jinwen)
        count++

        val chengShiu = hashMapOf(
            "name" to "正修科技大學",
            "nameEn" to "Cheng Shiu University",
            "type" to "PRIVATE",
            "address" to "高雄市三民區民族一路900號",
            "city" to "高雄市",
            "district" to "三民區",
            "founded" to 1966,
            "website" to "https://www.csu.edu.tw",
            "contact" to hashMapOf(
                "phone" to "+886-7-615-8000",
                "email" to "admissions@oist.edu.tw"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 110000,
                    "perSemester" to 55000
                ),
                "graduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 120000,
                    "perSemester" to 60000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 64,
                "qs" to 901,
                "timesHigherEd" to 1001
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學")
            )
        )
        batch.set(db.collection("universities").document(), chengShiu)
        count++

        val ocu = hashMapOf(
            "name" to "僑光科技大學",
            "nameEn" to "Overseas Chinese University",
            "type" to "PRIVATE",
            "address" to "台中市霧峰區吉峰東路168號",
            "city" to "台中市",
            "district" to "霧峰區",
            "founded" to 1990,
            "website" to "https://www.ocu.edu.tw",
            "contact" to hashMapOf(
                "phone" to "+886-4-2332-3456",
                "email" to "admissions@ocu.edu.tw"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 110000,
                    "perSemester" to 55000
                ),
                "graduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 120000,
                    "perSemester" to 60000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 65,
                "qs" to 901,
                "timesHigherEd" to 1001
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工程學", "工商管理", "設計學", "計算機科學與技術", "社會科學")
            )
        )
        batch.set(db.collection("universities").document(), ocu)
        count++

        val ntus = hashMapOf(
            "name" to "國立台灣體育運動大學",
            "nameEn" to "National Taiwan Sport University",
            "type" to "PUBLIC",
            "address" to "台北市中正區貴陽街一段56號",
            "city" to "台北市",
            "district" to "中正區",
            "founded" to 1947,
            "website" to "https://www.ntus.edu.tw",
            "contact" to hashMapOf(
                "phone" to "+886-2-2322-2200",
                "email" to "admissions@ntus.edu.tw"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 90000,
                    "perSemester" to 45000
                ),
                "graduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 100000,
                    "perSemester" to 50000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 66,
                "qs" to 901,
                "timesHigherEd" to 1001
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("體育學", "運動科學", "教育學", "社會科學", "人文學科")
            )
        )
        batch.set(db.collection("universities").document(), ntus)
        count++

        val mcut = hashMapOf(
            "name" to "明志科技大學",
            "nameEn" to "Ming Chi University of Technology",
            "type" to "PRIVATE",
            "address" to "台北市松山區健康路260號",
            "city" to "台北市",
            "district" to "松山區",
            "founded" to 1965,
            "website" to "https://www.mcut.edu.tw",
            "contact" to hashMapOf(
                "phone" to "+886-2-2766-3100",
                "email" to "admissions@must.edu.tw"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 110000,
                    "perSemester" to 55000
                ),
                "graduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 120000,
                    "perSemester" to 60000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 67,
                "qs" to 901,
                "timesHigherEd" to 1001
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工商管理", "設計學", "傳播學", "社會科學", "人文學科")
            )
        )
        batch.set(db.collection("universities").document(), mcut)
        count++

        val kyu = hashMapOf(
            "name" to "高雄應用科技大學",
            "nameEn" to "Kao Yuan University",
            "type" to "PRIVATE",
            "address" to "高雄市楠梓區高雄大學路700號",
            "city" to "高雄市",
            "district" to "楠梓區",
            "founded" to 2000,
            "website" to "https://www.kyu.edu.tw",
            "contact" to hashMapOf(
                "phone" to "+886-7-591-9000",
                "email" to "admissions@kau.edu.tw"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 110000,
                    "perSemester" to 55000
                ),
                "graduate" to hashMapOf(
                    "currency" to "TWD",
                    "perYear" to 120000,
                    "perSemester" to 60000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 68,
                "qs" to 901,
                "timesHigherEd" to 1001
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工程學", "工商管理", "社會科學", "人文學科", "計算機科學與技術")
            )
        )
        batch.set(db.collection("universities").document(), kyu)
        count++

        // === 中國大陸頂尖大學 ===
        
        val tsinghua = hashMapOf(
            "name" to "清華大學",
            "nameEn" to "Tsinghua University",
            "type" to "PUBLIC",
            "address" to "北京市海淀區清華園1號",
            "city" to "北京市",
            "district" to "海淀區",
            "founded" to 1911,
            "website" to "https://www.tsinghua.edu.cn",
            "contact" to hashMapOf(
                "phone" to "+86-10-6278-3114",
                "email" to "admissions@tsinghua.edu.cn"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 22000,
                    "perSemester" to 11000
                ),
                "graduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 24000,
                    "perSemester" to 12000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 1,
                "qs" to 25,
                "timesHigherEd" to 12
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工程學", "自然科學", "計算機科學與技術", "工商管理", "社會科學", "人文學科", "醫學", "法學")
            )
        )
        batch.set(db.collection("universities").document(), tsinghua)
        count++

        val pku = hashMapOf(
            "name" to "北京大學",
            "nameEn" to "Peking University",
            "type" to "PUBLIC",
            "address" to "北京市海淀區雙清路30號",
            "city" to "北京市",
            "district" to "海淀區",
            "founded" to 1898,
            "website" to "https://www.pku.edu.cn",
            "contact" to hashMapOf(
                "phone" to "+86-10-6275-1401",
                "email" to "admissions@pku.edu.cn"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 22000,
                    "perSemester" to 11000
                ),
                "graduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 24000,
                    "perSemester" to 12000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 2,
                "qs" to 17,
                "timesHigherEd" to 14
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("人文學科", "社會科學", "自然科學", "醫學", "法學", "工商管理", "計算機科學與技術")
            )
        )
        batch.set(db.collection("universities").document(), pku)
        count++

        val tongji = hashMapOf(
            "name" to "同濟大學",
            "nameEn" to "Tongji University",
            "type" to "PUBLIC",
            "address" to "上海市楊浦區四平路1239號",
            "city" to "上海市",
            "district" to "楊浦區",
            "founded" to 1907,
            "website" to "https://www.tongji.edu.cn",
            "contact" to hashMapOf(
                "phone" to "+86-21-6598-2266",
                "email" to "admissions@tongji.edu.cn"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 20000,
                    "perSemester" to 10000
                ),
                "graduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 22000,
                    "perSemester" to 11000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 3,
                "qs" to 212,
                "timesHigherEd" to 151
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工程學", "建築學", "自然科學", "工商管理", "計算機科學與技術", "醫學")
            )
        )
        batch.set(db.collection("universities").document(), tongji)
        count++

        val sjtu = hashMapOf(
            "name" to "上海交通大學",
            "nameEn" to "Shanghai Jiao Tong University",
            "type" to "PUBLIC",
            "address" to "上海市閔行區東川路800號",
            "city" to "上海市",
            "district" to "閔行區",
            "founded" to 1896,
            "website" to "https://www.sjtu.edu.cn",
            "contact" to hashMapOf(
                "phone" to "+86-21-3420-6045",
                "email" to "admissions@sjtu.edu.cn"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 22000,
                    "perSemester" to 11000
                ),
                "graduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 24000,
                    "perSemester" to 12000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 4,
                "qs" to 47,
                "timesHigherEd" to 43
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工程學", "醫學", "自然科學", "工商管理", "計算機科學與技術", "社會科學")
            )
        )
        batch.set(db.collection("universities").document(), sjtu)
        count++

        val fudan = hashMapOf(
            "name" to "復旦大學",
            "nameEn" to "Fudan University",
            "type" to "PUBLIC",
            "address" to "上海市楊浦區復旦路220號",
            "city" to "上海市",
            "district" to "楊浦區",
            "founded" to 1905,
            "website" to "https://www.fudan.edu.cn",
            "contact" to hashMapOf(
                "phone" to "+86-21-6564-2222",
                "email" to "admissions@fudan.edu.cn"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 22000,
                    "perSemester" to 11000
                ),
                "graduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 24000,
                    "perSemester" to 12000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 5,
                "qs" to 44,
                "timesHigherEd" to 50
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("人文學科", "社會科學", "自然科學", "醫學", "工商管理", "計算機科學與技術")
            )
        )
        batch.set(db.collection("universities").document(), fudan)
        count++

        val zju = hashMapOf(
            "name" to "浙江大學",
            "nameEn" to "Zhejiang University",
            "type" to "PUBLIC",
            "address" to "杭州市西湖區余杭塘路866號",
            "city" to "杭州市",
            "district" to "西湖區",
            "founded" to 1897,
            "website" to "https://www.zju.edu.cn",
            "contact" to hashMapOf(
                "phone" to "+86-571-8795-1222",
                "email" to "admissions@zju.edu.cn"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 22000,
                    "perSemester" to 11000
                ),
                "graduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 24000,
                    "perSemester" to 12000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 6,
                "qs" to 47,
                "timesHigherEd" to 55
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工程學", "自然科學", "醫學", "工商管理", "計算機科學與技術", "社會科學", "人文學科")
            )
        )
        batch.set(db.collection("universities").document(), zju)
        count++

        val nju = hashMapOf(
            "name" to "南京大學",
            "nameEn" to "Nanjing University",
            "type" to "PUBLIC",
            "address" to "南京市鼓樓區漢口路22號",
            "city" to "南京市",
            "district" to "鼓樓區",
            "founded" to 1902,
            "website" to "https://www.nju.edu.cn",
            "contact" to hashMapOf(
                "phone" to "+86-25-8359-3186",
                "email" to "admissions@nju.edu.cn"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 20000,
                    "perSemester" to 10000
                ),
                "graduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 22000,
                    "perSemester" to 11000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 7,
                "qs" to 141,
                "timesHigherEd" to 95
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("自然科學", "人文學科", "社會科學", "工程學", "計算機科學與技術", "醫學")
            )
        )
        batch.set(db.collection("universities").document(), nju)
        count++

        val whu = hashMapOf(
            "name" to "武漢大學",
            "nameEn" to "Wuhan University",
            "type" to "PUBLIC",
            "address" to "武漢市武昌區珞珈山",
            "city" to "武漢市",
            "district" to "武昌區",
            "founded" to 1893,
            "website" to "https://www.whu.edu.cn",
            "contact" to hashMapOf(
                "phone" to "+86-27-6875-4231",
                "email" to "admissions@whu.edu.cn"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 20000,
                    "perSemester" to 10000
                ),
                "graduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 22000,
                    "perSemester" to 11000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 8,
                "qs" to 194,
                "timesHigherEd" to 164
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("人文學科", "社會科學", "自然科學", "工程學", "計算機科學與技術", "醫學")
            )
        )
        batch.set(db.collection("universities").document(), whu)
        count++

        val scut = hashMapOf(
            "name" to "華南理工大學",
            "nameEn" to "South China University of Technology",
            "type" to "PUBLIC",
            "address" to "廣州市海珠區新港西路135號",
            "city" to "廣州市",
            "district" to "海珠區",
            "founded" to 1952,
            "website" to "https://www.scut.edu.cn",
            "contact" to hashMapOf(
                "phone" to "+86-20-8711-0000",
                "email" to "admissions@scut.edu.cn"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 20000,
                    "perSemester" to 10000
                ),
                "graduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 22000,
                    "perSemester" to 11000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 9,
                "qs" to 217,
                "timesHigherEd" to 151
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工程學", "自然科學", "計算機科學與技術", "工商管理", "設計學", "建築學")
            )
        )
        batch.set(db.collection("universities").document(), scut)
        count++

        val xjtu = hashMapOf(
            "name" to "西安交通大學",
            "nameEn" to "Xi'an Jiaotong University",
            "type" to "PUBLIC",
            "address" to "西安市雁塔區咸寧西路28號",
            "city" to "西安市",
            "district" to "雁塔區",
            "founded" to 1896,
            "website" to "https://www.xjtu.edu.cn",
            "contact" to hashMapOf(
                "phone" to "+86-29-8266-8888",
                "email" to "admissions@xjtu.edu.cn"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 20000,
                    "perSemester" to 10000
                ),
                "graduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 22000,
                    "perSemester" to 11000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 10,
                "qs" to 247,
                "timesHigherEd" to 151
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工程學", "自然科學", "計算機科學與技術", "醫學", "工商管理", "社會科學")
            )
        )
        batch.set(db.collection("universities").document(), xjtu)
        count++

        val buaa = hashMapOf(
            "name" to "北京航空航天大學",
            "nameEn" to "Beihang University",
            "type" to "PUBLIC",
            "address" to "北京市海淀區中關村南大街5號",
            "city" to "北京市",
            "district" to "海淀區",
            "founded" to 1952,
            "website" to "https://www.buaa.edu.cn",
            "contact" to hashMapOf(
                "phone" to "+86-10-8231-7658",
                "email" to "admissions@buaa.edu.cn"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 20000,
                    "perSemester" to 10000
                ),
                "graduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 22000,
                    "perSemester" to 11000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 11,
                "qs" to 301,
                "timesHigherEd" to 201
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("航空航天工程", "工程學", "計算機科學與技術", "自然科學", "工商管理")
            )
        )
        batch.set(db.collection("universities").document(), buaa)
        count++

        val bit = hashMapOf(
            "name" to "北京理工大學",
            "nameEn" to "Beijing Institute of Technology",
            "type" to "PUBLIC",
            "address" to "北京市海淀區清華園",
            "city" to "北京市",
            "district" to "海淀區",
            "founded" to 1940,
            "website" to "https://www.bit.edu.cn",
            "contact" to hashMapOf(
                "phone" to "+86-10-6891-3333",
                "email" to "admissions@bit.edu.cn"
            ),
            "tuition" to hashMapOf(
                "undergraduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 20000,
                    "perSemester" to 10000
                ),
                "graduate" to hashMapOf(
                    "currency" to "CNY",
                    "perYear" to 22000,
                    "perSemester" to 11000
                )
            ),
            "ranking" to hashMapOf(
                "domestic" to 12,
                "qs" to 355,
                "timesHigherEd" to 201
            ),
            "metadata" to hashMapOf(
                "disciplines" to listOf("工程學", "計算機科學與技術", "自然科學", "工商管理", "社會科學")
            )
        )
        batch.set(db.collection("universities").document(), bit)
        count++

        // 提交批次
        batch.commit().await()
        Result.success(count)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

