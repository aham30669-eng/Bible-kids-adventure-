package com.example.data

import com.example.R

object GameCatalog {

    val puzzleThemes: List<PuzzleTheme> = listOf(
        PuzzleTheme(
            id = "nativity",
            titleEn = "Birth of Jesus",
            titleUr = "Charni ka Manzar",
            subtitleEn = "A peaceful night in Bethlehem",
            verseRef = "Luke 2:7 (Luqa 2:7)",
            storyLessonEn = "God sent baby Jesus to bring love, light, and peace to the whole world.",
            storyLessonUr = "Khuda ne Nanhe Yisu ko poori dunya mein mohabbat, roshni aur aman lane ke liye bheja.",
            imageRes = R.drawable.img_puzzle_nativity,
            unlockCostCoins = 0,
            unlockedByDefault = true,
        ),
        PuzzleTheme(
            id = "noahs_ark",
            titleEn = "Noah's Ark",
            titleUr = "Nooh ki Kashti",
            subtitleEn = "Animals sailing under God's rainbow",
            verseRef = "Genesis 9:13 (Paidaish 9:13)",
            storyLessonEn = "Noah obeyed God, and God placed a bright rainbow in the sky as His promise.",
            storyLessonUr = "Nooh ne Khuda ki baat maani aur Khuda ne waaday ki nishani qaus-e-qazah dikhai.",
            imageRes = R.drawable.img_puzzle_noahs_ark,
            unlockCostCoins = 0,
            unlockedByDefault = true,
        ),
        PuzzleTheme(
            id = "david_goliath",
            titleEn = "David & Goliath",
            titleUr = "Dawood aur Jaloot",
            subtitleEn = "Small shepherd with big faith",
            verseRef = "1 Samuel 17:45",
            storyLessonEn = "With God by your side, you can be brave even when something looks very big.",
            storyLessonUr = "Agar Khuda aapke sath ho to bari mushkil mein bhi himmat aur jeet milti hai.",
            imageRes = R.drawable.img_puzzle_david_goliath,
            unlockCostCoins = 60,
            unlockedByDefault = false,
        ),
        PuzzleTheme(
            id = "jesus_children",
            titleEn = "Jesus Blessing Children",
            titleUr = "Yisu aur Bache",
            subtitleEn = "Every child is precious to Jesus",
            verseRef = "Mark 10:14-16 (Marqus 10:14)",
            storyLessonEn = "Jesus welcomed children warmly with open arms and blessed every one of them.",
            storyLessonUr = "Yisu ne bachon ko mohabbat se bulaya aur sab ko pyar aur barkat di.",
            imageRes = R.drawable.img_puzzle_jesus_children,
            unlockCostCoins = 100,
            unlockedByDefault = false,
        ),
        PuzzleTheme(
            id = "good_shepherd",
            titleEn = "The Good Shepherd",
            titleUr = "Acha Charwaha",
            subtitleEn = "Safe in Jesus' loving care",
            verseRef = "John 10:11 (Yuhanna 10:11)",
            storyLessonEn = "Jesus cares for us gently and always leads us along peaceful paths.",
            storyLessonUr = "Yisu aik achay charwahe ki tarah hamari dekh-bhaal aur hifazat karta hai.",
            imageRes = R.drawable.img_puzzle_good_shepherd,
            unlockCostCoins = 140,
            unlockedByDefault = false,
        ),
    )

    val badges: List<BadgeDefinition> = listOf(
        BadgeDefinition(
            id = "first_quiz",
            titleEn = "First Light",
            titleUr = "Pehli Roshni",
            descriptionEn = "Finish your very first Bible Quiz round",
            iconKey = "wb_sunny",
        ),
        BadgeDefinition(
            id = "quiz_scholar",
            titleEn = "Kalam Scholar",
            titleUr = "Kalam ka Talib",
            descriptionEn = "Answer 20 Bible quiz questions correctly",
            iconKey = "menu_book",
        ),
        BadgeDefinition(
            id = "perfect_round",
            titleEn = "Shining Star",
            titleUr = "Chamakdaar Sitara",
            descriptionEn = "Get every question right in a quiz round",
            iconKey = "auto_awesome",
        ),
        BadgeDefinition(
            id = "quiz_veteran",
            titleEn = "Faithful Seeker",
            titleUr = "Wafadar Khoji",
            descriptionEn = "Complete 5 Bible Quiz rounds",
            iconKey = "military_tech",
        ),
        BadgeDefinition(
            id = "puzzle_starter",
            titleEn = "Puzzle Starter",
            titleUr = "Puzzle Dost",
            descriptionEn = "Complete your first Kids Jesus Puzzle",
            iconKey = "extension",
        ),
        BadgeDefinition(
            id = "puzzle_hero",
            titleEn = "Story Builder",
            titleUr = "Kahaani Saaz",
            descriptionEn = "Complete 5 Bible story puzzles",
            iconKey = "workspace_premium",
        ),
        BadgeDefinition(
            id = "collector",
            titleEn = "Art Collector",
            titleUr = "Tasweer Jama-kar",
            descriptionEn = "Unlock 4 or more Bible story puzzles",
            iconKey = "palette",
        ),
        BadgeDefinition(
            id = "star_keeper",
            titleEn = "Golden Crown",
            titleUr = "Sunehra Taaj",
            descriptionEn = "Collect 25 stars across quizzes & puzzles",
            iconKey = "emoji_events",
        ),
    )

    fun puzzleById(id: String): PuzzleTheme =
        puzzleThemes.firstOrNull { it.id == id } ?: puzzleThemes.first()
}
