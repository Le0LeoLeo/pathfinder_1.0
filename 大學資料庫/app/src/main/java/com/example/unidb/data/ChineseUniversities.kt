package com.example.unidb.data

object ChineseUniversities {
    
    fun getChineseUniversities(): List<University> {
        return listOf(
            // 台灣大學
            University(
                name = "國立台灣大學",
                city = "台北市",
                ranking = 1,
                tuition = 50000
            ),
            University(
                name = "國立清華大學",
                city = "新竹市",
                ranking = 2,
                tuition = 48000
            ),
            University(
                name = "國立交通大學",
                city = "新竹市",
                ranking = 3,
                tuition = 46000
            ),
            University(
                name = "國立成功大學",
                city = "台南市",
                ranking = 4,
                tuition = 45000
            ),
            University(
                name = "國立政治大學",
                city = "台北市",
                ranking = 5,
                tuition = 42000
            ),
            University(
                name = "國立中央大學",
                city = "桃園市",
                ranking = 6,
                tuition = 40000
            ),
            University(
                name = "國立中山大學",
                city = "高雄市",
                ranking = 7,
                tuition = 38000
            ),
            University(
                name = "國立中興大學",
                city = "台中市",
                ranking = 8,
                tuition = 36000
            ),
            University(
                name = "國立台灣師範大學",
                city = "台北市",
                ranking = 9,
                tuition = 35000
            ),
            University(
                name = "國立台灣科技大學",
                city = "台北市",
                ranking = 10,
                tuition = 34000
            ),
            
            // 香港大學
            University(
                name = "香港大學",
                city = "香港",
                ranking = 11,
                tuition = 120000
            ),
            University(
                name = "香港中文大學",
                city = "香港",
                ranking = 12,
                tuition = 110000
            ),
            University(
                name = "香港科技大學",
                city = "香港",
                ranking = 13,
                tuition = 100000
            ),
            University(
                name = "香港理工大學",
                city = "香港",
                ranking = 14,
                tuition = 90000
            ),
            University(
                name = "香港城市大學",
                city = "香港",
                ranking = 15,
                tuition = 85000
            ),
            University(
                name = "香港浸會大學",
                city = "香港",
                ranking = 16,
                tuition = 80000
            ),
            University(
                name = "嶺南大學",
                city = "香港",
                ranking = 17,
                tuition = 75000
            ),
            University(
                name = "香港教育大學",
                city = "香港",
                ranking = 18,
                tuition = 70000
            ),
            
            // 澳門大學
            University(
                name = "澳門大學",
                city = "澳門",
                ranking = 19,
                tuition = 60000
            ),
            University(
                name = "澳門科技大學",
                city = "澳門",
                ranking = 20,
                tuition = 55000
            ),
            University(
                name = "澳門理工大學",
                city = "澳門",
                ranking = 21,
                tuition = 50000
            ),
            University(
                name = "澳門城市大學",
                city = "澳門",
                ranking = 22,
                tuition = 45000
            ),
            University(
                name = "聖若瑟大學",
                city = "澳門",
                ranking = 23,
                tuition = 40000
            ),
            
            // 中國大陸知名大學
            University(
                name = "北京大學",
                city = "北京市",
                ranking = 24,
                tuition = 8000
            ),
            University(
                name = "清華大學",
                city = "北京市",
                ranking = 25,
                tuition = 8000
            ),
            University(
                name = "復旦大學",
                city = "上海市",
                ranking = 26,
                tuition = 8000
            ),
            University(
                name = "上海交通大學",
                city = "上海市",
                ranking = 27,
                tuition = 8000
            ),
            University(
                name = "浙江大學",
                city = "杭州市",
                ranking = 28,
                tuition = 8000
            ),
            University(
                name = "中國科學技術大學",
                city = "合肥市",
                ranking = 29,
                tuition = 8000
            ),
            University(
                name = "南京大學",
                city = "南京市",
                ranking = 30,
                tuition = 8000
            ),
            University(
                name = "中山大學",
                city = "廣州市",
                ranking = 31,
                tuition = 8000
            ),
            University(
                name = "華中科技大學",
                city = "武漢市",
                ranking = 32,
                tuition = 8000
            ),
            University(
                name = "西安交通大學",
                city = "西安市",
                ranking = 33,
                tuition = 8000
            ),
            University(
                name = "哈爾濱工業大學",
                city = "哈爾濱市",
                ranking = 34,
                tuition = 8000
            ),
            University(
                name = "同濟大學",
                city = "上海市",
                ranking = 35,
                tuition = 8000
            ),
            University(
                name = "北京航空航天大學",
                city = "北京市",
                ranking = 36,
                tuition = 8000
            ),
            University(
                name = "天津大學",
                city = "天津市",
                ranking = 37,
                tuition = 8000
            ),
            University(
                name = "華南理工大學",
                city = "廣州市",
                ranking = 38,
                tuition = 8000
            ),
            University(
                name = "東南大學",
                city = "南京市",
                ranking = 39,
                tuition = 8000
            ),
            University(
                name = "大連理工大學",
                city = "大連市",
                ranking = 40,
                tuition = 8000
            ),
            University(
                name = "北京理工大學",
                city = "北京市",
                ranking = 41,
                tuition = 8000
            ),
            University(
                name = "西北工業大學",
                city = "西安市",
                ranking = 42,
                tuition = 8000
            ),
            University(
                name = "重慶大學",
                city = "重慶市",
                ranking = 43,
                tuition = 8000
            ),
            University(
                name = "電子科技大學",
                city = "成都市",
                ranking = 44,
                tuition = 8000
            ),
            University(
                name = "華東師範大學",
                city = "上海市",
                ranking = 45,
                tuition = 8000
            ),
            University(
                name = "北京師範大學",
                city = "北京市",
                ranking = 46,
                tuition = 8000
            ),
            University(
                name = "廈門大學",
                city = "廈門市",
                ranking = 47,
                tuition = 8000
            ),
            University(
                name = "山東大學",
                city = "濟南市",
                ranking = 48,
                tuition = 8000
            ),
            University(
                name = "四川大學",
                city = "成都市",
                ranking = 49,
                tuition = 8000
            ),
            University(
                name = "吉林大學",
                city = "長春市",
                ranking = 50,
                tuition = 8000
            )
        )
    }
}
