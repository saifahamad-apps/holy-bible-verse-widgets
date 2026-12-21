package com.holybibleversewidgets.app.data

import com.holybibleversewidgets.app.model.ReadyMadeWallpaper
import com.holybibleversewidgets.app.model.Verse
import com.holybibleversewidgets.app.model.VerseTopic
import com.holybibleversewidgets.app.model.WallpaperBackground
import com.holybibleversewidgets.app.model.WallpaperPattern
import java.time.LocalDate

/**
 * 200 strictly Old Testament King James Version (KJV, public domain) Bible verses
 * evenly balanced across 8 topics (25 per topic), plus 24 unique Ready-Made wallpapers.
 */
object VerseRepository {

    val allVerses: List<Verse> = listOf(
        // --- PEACE (9) ---
        Verse(
            id = 1,
            reference = "Numbers 6:24-26",
            book = "Numbers",
            text = "The LORD bless thee, and keep thee: The LORD make his face shine upon thee, and be gracious unto thee: The LORD lift up his countenance upon thee, and give thee peace.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 2,
            reference = "Psalm 4:8",
            book = "Psalms",
            text = "I will both lay me down in peace, and sleep: for thou, LORD, only makest me dwell in safety.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 3,
            reference = "Psalm 29:11",
            book = "Psalms",
            text = "The LORD will give strength unto his people; the LORD will bless his people with peace.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 4,
            reference = "Psalm 34:14",
            book = "Psalms",
            text = "Depart from evil, and do good; seek peace, and pursue it.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 5,
            reference = "Psalm 85:8",
            book = "Psalms",
            text = "I will hear what God the LORD will speak: for he will speak peace unto his people, and to his saints: but let them not turn again to folly.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 6,
            reference = "Psalm 119:165",
            book = "Psalms",
            text = "Great peace have they which love thy law: and nothing shall offend them.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 7,
            reference = "Proverbs 16:7",
            book = "Proverbs",
            text = "When a man's ways please the LORD, he maketh even his enemies to be at peace with him.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 8,
            reference = "Isaiah 26:3",
            book = "Isaiah",
            text = "Thou wilt keep him in perfect peace, whose mind is stayed on thee: because he trusteth in thee.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 9,
            reference = "Isaiah 54:10",
            book = "Isaiah",
            text = "For the mountains shall depart, and the hills be removed; but my kindness shall not depart from thee, neither shall the covenant of my peace be removed, saith the LORD that hath mercy on thee.",
            topic = VerseTopic.PEACE
        ),

        // --- STRENGTH (9) ---
        Verse(
            id = 10,
            reference = "Exodus 15:2",
            book = "Exodus",
            text = "The LORD is my strength and song, and he is become my salvation: he is my God, and I will prepare him an habitation; my father's God, and I will exalt him.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 11,
            reference = "1 Chronicles 16:11",
            book = "1 Chronicles",
            text = "Seek the LORD and his strength, seek his face continually.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 12,
            reference = "Nehemiah 8:10",
            book = "Nehemiah",
            text = "Then he said unto them, Go your way, eat the fat, and drink the sweet, and send portions unto them for whom nothing is prepared: for this day is holy unto our Lord: neither be ye sorry; for the joy of the LORD is your strength.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 13,
            reference = "Psalm 18:32",
            book = "Psalms",
            text = "It is God that girdeth me with strength, and maketh my way perfect.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 14,
            reference = "Psalm 28:7",
            book = "Psalms",
            text = "The LORD is my strength and my shield; my heart trusted in him, and I am helped: therefore my heart greatly rejoiceth; and with my song will I praise him.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 15,
            reference = "Psalm 46:1",
            book = "Psalms",
            text = "God is our refuge and strength, a very present help in trouble.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 16,
            reference = "Psalm 73:26",
            book = "Psalms",
            text = "My flesh and my heart faileth: but God is the strength of my heart, and my portion for ever.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 17,
            reference = "Isaiah 40:31",
            book = "Isaiah",
            text = "But they that wait upon the LORD shall renew their strength; they shall mount up with wings as eagles; they shall run, and not be weary; and they shall walk, and not faint.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 18,
            reference = "Habakkuk 3:19",
            book = "Habakkuk",
            text = "The LORD God is my strength, and he will make my feet like hinds' feet, and he will make me to walk upon mine high places.",
            topic = VerseTopic.STRENGTH
        ),

        // --- HOPE (9) ---
        Verse(
            id = 19,
            reference = "Psalm 31:24",
            book = "Psalms",
            text = "Be of good courage, and he shall strengthen your heart, all ye that hope in the LORD.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 20,
            reference = "Psalm 33:18",
            book = "Psalms",
            text = "Behold, the eye of the LORD is upon them that fear him, upon them that hope in his mercy;",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 21,
            reference = "Psalm 33:22",
            book = "Psalms",
            text = "Let thy mercy, O LORD, be upon us, according as we hope in thee.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 22,
            reference = "Psalm 39:7",
            book = "Psalms",
            text = "And now, Lord, what wait I for? my hope is in thee.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 23,
            reference = "Psalm 42:11",
            book = "Psalms",
            text = "Why art thou cast down, O my soul? and why art thou disquieted within me? hope thou in God: for I shall yet praise him, who is the health of my countenance, and my God.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 24,
            reference = "Psalm 71:5",
            book = "Psalms",
            text = "For thou art my hope, O Lord GOD: thou art my trust from my youth.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 25,
            reference = "Psalm 130:5",
            book = "Psalms",
            text = "I wait for the LORD, my soul doth wait, and in his word do I hope.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 26,
            reference = "Jeremiah 29:11",
            book = "Jeremiah",
            text = "For I know the thoughts that I think toward you, saith the LORD, thoughts of peace, and not of evil, to give you an expected end.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 27,
            reference = "Lamentations 3:24",
            book = "Lamentations",
            text = "The LORD is my portion, saith my soul; therefore will I hope in him.",
            topic = VerseTopic.HOPE
        ),

        // --- FAITH (9) ---
        Verse(
            id = 28,
            reference = "Deuteronomy 7:9",
            book = "Deuteronomy",
            text = "Know therefore that the LORD thy God, he is God, the faithful God, which keepeth covenant and mercy with them that love him and keep his commandments to a thousand generations;",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 29,
            reference = "2 Samuel 22:31",
            book = "2 Samuel",
            text = "As for God, his way is perfect; the word of the LORD is tried: he is a buckler to all them that trust in him.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 30,
            reference = "Psalm 9:10",
            book = "Psalms",
            text = "And they that know thy name will put their trust in thee: for thou, LORD, hast not forsaken them that seek thee.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 31,
            reference = "Psalm 37:3",
            book = "Psalms",
            text = "Trust in the LORD, and do good; so shalt thou dwell in the land, and verily thou shalt be fed.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 32,
            reference = "Psalm 56:3",
            book = "Psalms",
            text = "What time I am afraid, I will trust in thee.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 33,
            reference = "Psalm 62:8",
            book = "Psalms",
            text = "Trust in him at all times; ye people, pour out your heart before him: God is a refuge for us.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 34,
            reference = "Psalm 118:8",
            book = "Psalms",
            text = "It is better to trust in the LORD than to put confidence in man.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 35,
            reference = "Proverbs 3:5-6",
            book = "Proverbs",
            text = "Trust in the LORD with all thine heart; and lean not unto thine own understanding. In all thy ways acknowledge him, and he shall direct thy paths.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 36,
            reference = "Isaiah 26:4",
            book = "Isaiah",
            text = "Trust ye in the LORD for ever: for in the LORD JEHOVAH is everlasting strength:",
            topic = VerseTopic.FAITH
        ),

        // --- GUIDANCE (8) ---
        Verse(
            id = 37,
            reference = "Psalm 23:3",
            book = "Psalms",
            text = "He restoreth my soul: he leadeth me in the paths of righteousness for his name's sake.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 38,
            reference = "Psalm 25:4-5",
            book = "Psalms",
            text = "Shew me thy ways, O LORD; teach me thy paths. Lead me in thy truth, and teach me: for thou art the God of my salvation; on thee do I wait all the day.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 39,
            reference = "Psalm 32:8",
            book = "Psalms",
            text = "I will instruct thee and teach thee in the way which thou shalt go: I will guide thee with mine eye.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 40,
            reference = "Psalm 37:23",
            book = "Psalms",
            text = "The steps of a good man are ordered by the LORD: and he delighteth in his way.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 41,
            reference = "Psalm 119:105",
            book = "Psalms",
            text = "Thy word is a lamp unto my feet, and a light unto my path.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 42,
            reference = "Proverbs 16:9",
            book = "Proverbs",
            text = "A man's heart deviseth his way: but the LORD directeth his steps.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 43,
            reference = "Isaiah 30:21",
            book = "Isaiah",
            text = "And thine ears shall hear a word behind thee, saying, This is the way, walk ye in it, when ye turn to the right hand, and when ye turn to the left.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 44,
            reference = "Isaiah 58:11",
            book = "Isaiah",
            text = "And the LORD shall guide thee continually, and satisfy thy soul in drought, and make fat thy bones: and thou shalt be like a watered garden, and like a spring of water, whose waters fail not.",
            topic = VerseTopic.GUIDANCE
        ),

        // --- COMFORT (8) ---
        Verse(
            id = 45,
            reference = "Psalm 23:1-2",
            book = "Psalms",
            text = "The LORD is my shepherd; I shall not want. He maketh me to lie down in green pastures: he leadeth me beside the still waters.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 46,
            reference = "Psalm 23:4",
            book = "Psalms",
            text = "Yea, though I walk through the valley of the shadow of death, I will fear no evil: for thou art with me; thy rod and thy staff they comfort me.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 47,
            reference = "Psalm 34:18",
            book = "Psalms",
            text = "The LORD is nigh unto them that are of a broken heart; and saveth such as be of a contrite spirit.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 48,
            reference = "Psalm 55:22",
            book = "Psalms",
            text = "Cast thy burden upon the LORD, and he shall sustain thee: he shall never suffer the righteous to be moved.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 49,
            reference = "Psalm 94:19",
            book = "Psalms",
            text = "In the multitude of my thoughts within me thy comforts delight my soul.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 50,
            reference = "Psalm 147:3",
            book = "Psalms",
            text = "He healeth the broken in heart, and bindeth up their wounds.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 51,
            reference = "Isaiah 41:10",
            book = "Isaiah",
            text = "Fear thou not; for I am with thee: be not dismayed; for I am thy God: I will strengthen thee; yea, I will help thee; yea, I will uphold thee with the right hand of my righteousness.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 52,
            reference = "Nahum 1:7",
            book = "Nahum",
            text = "The LORD is good, a strong hold in the day of trouble; and he knoweth them that trust in him.",
            topic = VerseTopic.COMFORT
        ),

        // --- GRATITUDE (8) ---
        Verse(
            id = 53,
            reference = "1 Chronicles 16:34",
            book = "1 Chronicles",
            text = "O give thanks unto the LORD; for he is good; for his mercy endureth for ever.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 54,
            reference = "Psalm 7:17",
            book = "Psalms",
            text = "I will praise the LORD according to his righteousness: and will sing praise to the name of the LORD most high.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 55,
            reference = "Psalm 9:1",
            book = "Psalms",
            text = "I will praise thee, O LORD, with my whole heart; I will shew forth all thy marvellous works.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 56,
            reference = "Psalm 95:2",
            book = "Psalms",
            text = "Let us come before his presence with thanksgiving, and make a joyful noise unto him with psalms.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 57,
            reference = "Psalm 100:4",
            book = "Psalms",
            text = "Enter into his gates with thanksgiving, and into his courts with praise: be thankful unto him, and bless his name.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 58,
            reference = "Psalm 103:2",
            book = "Psalms",
            text = "Bless the LORD, O my soul, and forget not all his benefits:",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 59,
            reference = "Psalm 118:24",
            book = "Psalms",
            text = "This is the day which the LORD hath made; we will rejoice and be glad in it.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 60,
            reference = "Lamentations 3:22-23",
            book = "Lamentations",
            text = "It is of the LORD'S mercies that we are not consumed, because his compassions fail not. They are new every morning: great is thy faithfulness.",
            topic = VerseTopic.GRATITUDE
        ),

        // --- COURAGE (8) ---
        Verse(
            id = 61,
            reference = "Deuteronomy 31:6",
            book = "Deuteronomy",
            text = "Be strong and of a good courage, fear not, nor be afraid of them: for the LORD thy God, he it is that doth go with thee; he will not fail thee, nor forsake thee.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 62,
            reference = "Joshua 1:9",
            book = "Joshua",
            text = "Have not I commanded thee? Be strong and of a good courage; be not afraid, neither be thou dismayed: for the LORD thy God is with thee whithersoever thou goest.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 63,
            reference = "1 Chronicles 28:20",
            book = "1 Chronicles",
            text = "And David said to Solomon his son, Be strong and of good courage, and do it: fear not, nor be dismayed: for the LORD God, even my God, will be with thee; he will not fail thee, nor forsake thee, until thou hast finished all the work for the service of the house of the LORD.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 64,
            reference = "Psalm 27:1",
            book = "Psalms",
            text = "The LORD is my light and my salvation; whom shall I fear? the LORD is the strength of my life; of whom shall I be afraid?",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 65,
            reference = "Psalm 27:14",
            book = "Psalms",
            text = "Wait on the LORD: be of good courage, and he shall strengthen thine heart: wait, I say, on the LORD.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 66,
            reference = "Psalm 118:6",
            book = "Psalms",
            text = "The LORD is on my side; I will not fear: what can man do unto me?",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 67,
            reference = "Proverbs 28:1",
            book = "Proverbs",
            text = "The wicked flee when no man pursueth: but the righteous are bold as a lion.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 68,
            reference = "Isaiah 12:2",
            book = "Isaiah",
            text = "Behold, God is my salvation; I will trust, and not be afraid: for the LORD JEHOVAH is my strength and my song; he also is become my salvation.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 69,
            reference = "Leviticus 26:6",
            book = "Leviticus",
            text = "And I will give peace in the land, and ye shall lie down, and none shall make you afraid.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 70,
            reference = "Job 22:21",
            book = "Job",
            text = "Acquaint now thyself with him, and be at peace: thereby good shall come unto thee.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 71,
            reference = "Psalm 37:11",
            book = "Psalms",
            text = "But the meek shall inherit the earth; and shall delight themselves in the abundance of peace.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 72,
            reference = "Psalm 37:37",
            book = "Psalms",
            text = "Mark the perfect man, and behold the upright: for the end of that man is peace.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 73,
            reference = "Psalm 46:10",
            book = "Psalms",
            text = "Be still, and know that I am God: I will be exalted among the heathen, I will be exalted in the earth.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 74,
            reference = "Psalm 55:18",
            book = "Psalms",
            text = "He hath delivered my soul in peace from the battle that was against me: for there were many with me.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 75,
            reference = "Psalm 122:7",
            book = "Psalms",
            text = "Peace be within thy walls, and prosperity within thy palaces.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 76,
            reference = "Proverbs 3:17",
            book = "Proverbs",
            text = "Her ways are ways of pleasantness, and all her paths are peace.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 77,
            reference = "Proverbs 12:20",
            book = "Proverbs",
            text = "Deceit is in the heart of them that imagine evil: but to the counsellors of peace is joy.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 78,
            reference = "Proverbs 14:30",
            book = "Proverbs",
            text = "A sound heart is the life of the flesh: but envy the rottenness of the bones.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 79,
            reference = "Isaiah 26:12",
            book = "Isaiah",
            text = "LORD, thou wilt ordain peace for us: for thou also hast wrought all our works in us.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 80,
            reference = "Isaiah 32:17",
            book = "Isaiah",
            text = "And the work of righteousness shall be peace; and the effect of righteousness quietness and assurance for ever.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 81,
            reference = "Isaiah 32:18",
            book = "Isaiah",
            text = "And my people shall dwell in a peaceable habitation, and in sure dwellings, and in quiet resting places.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 82,
            reference = "Isaiah 55:12",
            book = "Isaiah",
            text = "For ye shall go out with joy, and be led forth with peace: the mountains and the hills shall break forth before you into singing.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 83,
            reference = "Jeremiah 33:6",
            book = "Jeremiah",
            text = "Behold, I will bring it health and cure, and I will cure them, and will reveal unto them the abundance of peace and truth.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 84,
            reference = "Zechariah 8:19",
            book = "Zechariah",
            text = "Therefore love the truth and peace.",
            topic = VerseTopic.PEACE
        ),
        Verse(
            id = 85,
            reference = "Deuteronomy 33:25",
            book = "Deuteronomy",
            text = "Thy shoes shall be iron and brass; and as thy days, so shall thy strength be.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 86,
            reference = "1 Samuel 2:2",
            book = "1 Samuel",
            text = "There is none holy as the LORD: for there is none beside thee: neither is there any rock like our God.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 87,
            reference = "2 Samuel 22:33",
            book = "2 Samuel",
            text = "God is my strength and power: and he maketh my way perfect.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 88,
            reference = "1 Chronicles 29:12",
            book = "1 Chronicles",
            text = "Both riches and honour come of thee, and thou reignest over all; and in thine hand is power and might; and in thine hand it is to make great, and to give strength unto all.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 89,
            reference = "Psalm 18:1-2",
            book = "Psalms",
            text = "I will love thee, O LORD, my strength. The LORD is my rock, and my fortress, and my deliverer.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 90,
            reference = "Psalm 28:8",
            book = "Psalms",
            text = "The LORD is their strength, and he is the saving strength of his anointed.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 91,
            reference = "Psalm 29:1",
            book = "Psalms",
            text = "Give unto the LORD, O ye mighty, give unto the LORD glory and strength.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 92,
            reference = "Psalm 59:17",
            book = "Psalms",
            text = "Unto thee, O my strength, will I sing: for God is my defence, and the God of my mercy.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 93,
            reference = "Psalm 68:35",
            book = "Psalms",
            text = "The God of Israel is he that giveth strength and power unto his people. Blessed be God.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 94,
            reference = "Psalm 84:5",
            book = "Psalms",
            text = "Blessed is the man whose strength is in thee; in whose heart are the ways of them.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 95,
            reference = "Psalm 84:7",
            book = "Psalms",
            text = "They go from strength to strength, every one of them in Zion appeareth before God.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 96,
            reference = "Psalm 138:3",
            book = "Psalms",
            text = "In the day when I cried thou answeredst me, and strengthenedst me with strength in my soul.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 97,
            reference = "Proverbs 18:10",
            book = "Proverbs",
            text = "The name of the LORD is a strong tower: the righteous runneth into it, and is safe.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 98,
            reference = "Isaiah 33:2",
            book = "Isaiah",
            text = "O LORD, be gracious unto us; we have waited for thee: be thou their arm every morning, our salvation also in the time of trouble.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 99,
            reference = "Isaiah 40:29",
            book = "Isaiah",
            text = "He giveth power to the faint; and to them that have no might he increaseth strength.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 100,
            reference = "Zechariah 4:6",
            book = "Zechariah",
            text = "Not by might, nor by power, but by my spirit, saith the LORD of hosts.",
            topic = VerseTopic.STRENGTH
        ),
        Verse(
            id = 101,
            reference = "Job 11:18",
            book = "Job",
            text = "And thou shalt be secure, because there is hope; yea, thou shalt dig about thee, and thou shalt take thy rest in safety.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 102,
            reference = "Psalm 16:9",
            book = "Psalms",
            text = "Therefore my heart is glad, and my glory rejoiceth: my flesh also shall rest in hope.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 103,
            reference = "Psalm 25:3",
            book = "Psalms",
            text = "Yea, let none that wait on thee be ashamed: let them be ashamed which transgress without cause.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 104,
            reference = "Psalm 30:5",
            book = "Psalms",
            text = "Weeping may endure for a night, but joy cometh in the morning.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 105,
            reference = "Psalm 38:15",
            book = "Psalms",
            text = "For in thee, O LORD, do I hope: thou wilt hear, O Lord my God.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 106,
            reference = "Psalm 62:5",
            book = "Psalms",
            text = "My soul, wait thou only upon God; for my expectation is from him.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 107,
            reference = "Psalm 71:14",
            book = "Psalms",
            text = "But I will hope continually, and will yet praise thee more and more.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 108,
            reference = "Psalm 119:114",
            book = "Psalms",
            text = "Thou art my hiding place and my shield: I hope in thy word.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 109,
            reference = "Psalm 130:7",
            book = "Psalms",
            text = "Let Israel hope in the LORD: for with the LORD there is mercy, and with him is plenteous redemption.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 110,
            reference = "Psalm 146:5",
            book = "Psalms",
            text = "Happy is he that hath the God of Jacob for his help, whose hope is in the LORD his God.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 111,
            reference = "Psalm 147:11",
            book = "Psalms",
            text = "The LORD taketh pleasure in them that fear him, in those that hope in his mercy.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 112,
            reference = "Proverbs 23:18",
            book = "Proverbs",
            text = "For surely there is an end; and thine expectation shall not be cut off.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 113,
            reference = "Isaiah 43:19",
            book = "Isaiah",
            text = "Behold, I will do a new thing; now it shall spring forth; shall ye not know it? I will even make a way in the wilderness, and rivers in the desert.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 114,
            reference = "Jeremiah 17:7",
            book = "Jeremiah",
            text = "Blessed is the man that trusteth in the LORD, and whose hope the LORD is.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 115,
            reference = "Lamentations 3:25",
            book = "Lamentations",
            text = "The LORD is good unto them that wait for him, to the soul that seeketh him.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 116,
            reference = "Joel 3:16",
            book = "Joel",
            text = "The LORD will be the hope of his people, and the strength of the children of Israel.",
            topic = VerseTopic.HOPE
        ),
        Verse(
            id = 117,
            reference = "Genesis 15:6",
            book = "Genesis",
            text = "And he believed in the LORD; and he counted it to him for righteousness.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 118,
            reference = "Deuteronomy 32:4",
            book = "Deuteronomy",
            text = "He is the Rock, his work is perfect: for all his ways are judgment: a God of truth and without iniquity, just and right is he.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 119,
            reference = "2 Chronicles 20:20",
            book = "2 Chronicles",
            text = "Believe in the LORD your God, so shall ye be established; believe his prophets, so shall ye prosper.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 120,
            reference = "Psalm 13:5",
            book = "Psalms",
            text = "But I have trusted in thy mercy; my heart shall rejoice in thy salvation.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 121,
            reference = "Psalm 20:7",
            book = "Psalms",
            text = "Some trust in chariots, and some in horses: but we will remember the name of the LORD our God.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 122,
            reference = "Psalm 31:14",
            book = "Psalms",
            text = "But I trusted in thee, O LORD: I said, Thou art my God.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 123,
            reference = "Psalm 33:4",
            book = "Psalms",
            text = "For the word of the LORD is right; and all his works are done in truth.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 124,
            reference = "Psalm 37:5",
            book = "Psalms",
            text = "Commit thy way unto the LORD; trust also in him; and he shall bring it to pass.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 125,
            reference = "Psalm 40:4",
            book = "Psalms",
            text = "Blessed is that man that maketh the LORD his trust, and respecteth not the proud, nor such as turn aside to lies.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 126,
            reference = "Psalm 91:2",
            book = "Psalms",
            text = "I will say of the LORD, He is my refuge and my fortress: my God; in him will I trust.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 127,
            reference = "Psalm 112:7",
            book = "Psalms",
            text = "He shall not be afraid of evil tidings: his heart is fixed, trusting in the LORD.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 128,
            reference = "Psalm 125:1",
            book = "Psalms",
            text = "They that trust in the LORD shall be as mount Zion, which cannot be removed, but abideth for ever.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 129,
            reference = "Proverbs 16:20",
            book = "Proverbs",
            text = "He that handleth a matter wisely shall find good: and whoso trusteth in the LORD, happy is he.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 130,
            reference = "Proverbs 29:25",
            book = "Proverbs",
            text = "The fear of man bringeth a snare: but whoso putteth his trust in the LORD shall be safe.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 131,
            reference = "Proverbs 30:5",
            book = "Proverbs",
            text = "Every word of God is pure: he is a shield unto them that put their trust in him.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 132,
            reference = "Habakkuk 2:4",
            book = "Habakkuk",
            text = "Behold, his soul which is lifted up is not upright in him: but the just shall live by his faith.",
            topic = VerseTopic.FAITH
        ),
        Verse(
            id = 133,
            reference = "Exodus 13:21",
            book = "Exodus",
            text = "And the LORD went before them by day in a pillar of a cloud, to lead them the way; and by night in a pillar of fire, to give them light.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 134,
            reference = "Deuteronomy 1:33",
            book = "Deuteronomy",
            text = "Who went in the way before you, to search you out a place to pitch your tents in, in fire by night, to shew you by what way ye should go.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 135,
            reference = "Psalm 5:8",
            book = "Psalms",
            text = "Lead me, O LORD, in thy righteousness because of mine enemies; make thy way straight before my face.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 136,
            reference = "Psalm 16:11",
            book = "Psalms",
            text = "Thou wilt shew me the path of life: in thy presence is fulness of joy; at thy right hand there are pleasures for evermore.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 137,
            reference = "Psalm 25:9",
            book = "Psalms",
            text = "The meek will he guide in judgment: and the meek will he teach his way.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 138,
            reference = "Psalm 27:11",
            book = "Psalms",
            text = "Teach me thy way, O LORD, and lead me in a plain path, because of mine enemies.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 139,
            reference = "Psalm 31:3",
            book = "Psalms",
            text = "For thou art my rock and my fortress; therefore for thy name's sake lead me, and guide me.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 140,
            reference = "Psalm 43:3",
            book = "Psalms",
            text = "O send out thy light and thy truth: let them lead me; let them bring me unto thy holy hill, and to thy tabernacles.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 141,
            reference = "Psalm 48:14",
            book = "Psalms",
            text = "For this God is our God for ever and ever: he will be our guide even unto death.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 142,
            reference = "Psalm 73:24",
            book = "Psalms",
            text = "Thou shalt guide me with thy counsel, and afterward receive me to glory.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 143,
            reference = "Psalm 86:11",
            book = "Psalms",
            text = "Teach me thy way, O LORD; I will walk in thy truth: unite my heart to fear thy name.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 144,
            reference = "Psalm 119:133",
            book = "Psalms",
            text = "Order my steps in thy word: and let not any iniquity have dominion over me.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 145,
            reference = "Psalm 139:10",
            book = "Psalms",
            text = "Even there shall thy hand lead me, and thy right hand shall hold me.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 146,
            reference = "Psalm 143:10",
            book = "Psalms",
            text = "Teach me to do thy will; for thou art my God: thy spirit is good; lead me into the land of uprightness.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 147,
            reference = "Proverbs 4:18",
            book = "Proverbs",
            text = "But the path of the just is as the shining light, that shineth more and more unto the perfect day.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 148,
            reference = "Proverbs 16:3",
            book = "Proverbs",
            text = "Commit thy works unto the LORD, and thy thoughts shall be established.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 149,
            reference = "Isaiah 48:17",
            book = "Isaiah",
            text = "I am the LORD thy God which teacheth thee to profit, which leadeth thee by the way that thou shouldest go.",
            topic = VerseTopic.GUIDANCE
        ),
        Verse(
            id = 150,
            reference = "Exodus 33:14",
            book = "Exodus",
            text = "And he said, My presence shall go with thee, and I will give thee rest.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 151,
            reference = "Deuteronomy 33:27",
            book = "Deuteronomy",
            text = "The eternal God is thy refuge, and underneath are the everlasting arms.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 152,
            reference = "Psalm 9:9",
            book = "Psalms",
            text = "The LORD also will be a refuge for the oppressed, a refuge in times of trouble.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 153,
            reference = "Psalm 34:17",
            book = "Psalms",
            text = "The righteous cry, and the LORD heareth, and delivereth them out of all their troubles.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 154,
            reference = "Psalm 40:1",
            book = "Psalms",
            text = "I waited patiently for the LORD; and he inclined unto me, and heard my cry.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 155,
            reference = "Psalm 56:8",
            book = "Psalms",
            text = "Thou tellest my wanderings: put thou my tears into thy bottle: are they not in thy book?",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 156,
            reference = "Psalm 61:2",
            book = "Psalms",
            text = "From the end of the earth will I cry unto thee, when my heart is overwhelmed: lead me to the rock that is higher than I.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 157,
            reference = "Psalm 71:21",
            book = "Psalms",
            text = "Thou shalt increase my greatness, and comfort me on every side.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 158,
            reference = "Psalm 86:17",
            book = "Psalms",
            text = "Shew me a token for good; because thou, LORD, hast holpen me, and comforted me.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 159,
            reference = "Psalm 91:4",
            book = "Psalms",
            text = "He shall cover thee with his feathers, and under his wings shalt thou trust: his truth shall be thy shield and buckler.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 160,
            reference = "Psalm 119:50",
            book = "Psalms",
            text = "This is my comfort in my affliction: for thy word hath quickened me.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 161,
            reference = "Psalm 121:7-8",
            book = "Psalms",
            text = "The LORD shall preserve thee from all evil: he shall preserve thy soul. The LORD shall preserve thy going out and thy coming in from this time forth, and even for evermore.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 162,
            reference = "Isaiah 40:1",
            book = "Isaiah",
            text = "Comfort ye, comfort ye my people, saith your God.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 163,
            reference = "Isaiah 43:2",
            book = "Isaiah",
            text = "When thou passest through the waters, I will be with thee; and through the rivers, they shall not overflow thee.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 164,
            reference = "Isaiah 49:13",
            book = "Isaiah",
            text = "For the LORD hath comforted his people, and will have mercy upon his afflicted.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 165,
            reference = "Isaiah 66:13",
            book = "Isaiah",
            text = "As one whom his mother comforteth, so will I comfort you; and ye shall be comforted in Jerusalem.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 166,
            reference = "Jeremiah 31:13",
            book = "Jeremiah",
            text = "For I will turn their mourning into joy, and will comfort them, and make them rejoice from their sorrow.",
            topic = VerseTopic.COMFORT
        ),
        Verse(
            id = 167,
            reference = "1 Chronicles 29:13",
            book = "1 Chronicles",
            text = "Now therefore, our God, we thank thee, and praise thy glorious name.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 168,
            reference = "Psalm 18:49",
            book = "Psalms",
            text = "Therefore will I give thanks unto thee, O LORD, among the heathen, and sing praises unto thy name.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 169,
            reference = "Psalm 35:18",
            book = "Psalms",
            text = "I will give thee thanks in the great congregation: I will praise thee among much people.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 170,
            reference = "Psalm 30:12",
            book = "Psalms",
            text = "To the end that my glory may sing praise to thee, and not be silent. O LORD my God, I will give thanks unto thee for ever.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 171,
            reference = "Psalm 34:1",
            book = "Psalms",
            text = "I will bless the LORD at all times: his praise shall continually be in my mouth.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 172,
            reference = "Psalm 50:14",
            book = "Psalms",
            text = "Offer unto God thanksgiving; and pay thy vows unto the most High.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 173,
            reference = "Psalm 69:30",
            book = "Psalms",
            text = "I will praise the name of God with a song, and will magnify him with thanksgiving.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 174,
            reference = "Psalm 75:1",
            book = "Psalms",
            text = "Unto thee, O God, do we give thanks, unto thee do we give thanks: for that thy name is near thy wondrous works declare.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 175,
            reference = "Psalm 92:1",
            book = "Psalms",
            text = "It is a good thing to give thanks unto the LORD, and to sing praises unto thy name, O most High.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 176,
            reference = "Psalm 105:1",
            book = "Psalms",
            text = "O give thanks unto the LORD; call upon his name: make known his deeds among the people.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 177,
            reference = "Psalm 106:1",
            book = "Psalms",
            text = "Praise ye the LORD. O give thanks unto the LORD; for he is good: for his mercy endureth for ever.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 178,
            reference = "Psalm 107:8",
            book = "Psalms",
            text = "Oh that men would praise the LORD for his goodness, and for his wonderful works to the children of men!",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 179,
            reference = "Psalm 111:1",
            book = "Psalms",
            text = "Praise ye the LORD. I will praise the LORD with my whole heart, in the assembly of the upright, and in the congregation.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 180,
            reference = "Psalm 116:17",
            book = "Psalms",
            text = "I will offer to thee the sacrifice of thanksgiving, and will call upon the name of the LORD.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 181,
            reference = "Psalm 136:26",
            book = "Psalms",
            text = "O give thanks unto the God of heaven: for his mercy endureth for ever.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 182,
            reference = "Psalm 100:5",
            book = "Psalms",
            text = "For the LORD is good; his mercy is everlasting; and his truth endureth to all generations.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 183,
            reference = "Psalm 145:2",
            book = "Psalms",
            text = "Every day will I bless thee; and I will praise thy name for ever and ever.",
            topic = VerseTopic.GRATITUDE
        ),
        Verse(
            id = 184,
            reference = "Exodus 14:14",
            book = "Exodus",
            text = "The LORD shall fight for you, and ye shall hold your peace.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 185,
            reference = "Deuteronomy 3:22",
            book = "Deuteronomy",
            text = "Ye shall not fear them: for the LORD your God he shall fight for you.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 186,
            reference = "Deuteronomy 20:4",
            book = "Deuteronomy",
            text = "For the LORD your God is he that goeth with you, to fight for you against your enemies, to save you.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 187,
            reference = "Deuteronomy 31:8",
            book = "Deuteronomy",
            text = "And the LORD, he it is that doth go before thee; he will be with thee, he will not fail thee, neither forsake thee: fear not, neither be dismayed.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 188,
            reference = "Joshua 1:7",
            book = "Joshua",
            text = "Only be thou strong and very courageous, that thou mayest observe to do according to all the law.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 189,
            reference = "Joshua 10:25",
            book = "Joshua",
            text = "Fear not, nor be dismayed, be strong and of good courage.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 190,
            reference = "2 Samuel 10:12",
            book = "2 Samuel",
            text = "Be of good courage, and let us play the men for our people, and for the cities of our God: and the LORD do that which seemeth him good.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 191,
            reference = "2 Chronicles 15:7",
            book = "2 Chronicles",
            text = "Be ye strong therefore, and let not your hands be weak: for your work shall be rewarded.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 192,
            reference = "2 Chronicles 32:7",
            book = "2 Chronicles",
            text = "Be strong and courageous, be not afraid nor dismayed: for there be more with us than with him.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 193,
            reference = "Ezra 10:4",
            book = "Ezra",
            text = "Arise; for this matter belongeth unto thee: we also will be with thee: be of good courage, and do it.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 194,
            reference = "Psalm 3:6",
            book = "Psalms",
            text = "I will not be afraid of ten thousands of people, that have set themselves against me round about.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 195,
            reference = "Psalm 27:3",
            book = "Psalms",
            text = "Though an host should encamp against me, my heart shall not fear: though war should rise against me, in this will I be confident.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 196,
            reference = "Psalm 46:2",
            book = "Psalms",
            text = "Therefore will not we fear, though the earth be removed, and though the mountains be carried into the midst of the sea.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 197,
            reference = "Psalm 56:11",
            book = "Psalms",
            text = "In God have I put my trust: I will not be afraid what man can do unto me.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 198,
            reference = "Isaiah 35:4",
            book = "Isaiah",
            text = "Say to them that are of a fearful heart, Be strong, fear not: behold, your God will come and save you.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 199,
            reference = "Isaiah 41:13",
            book = "Isaiah",
            text = "For I the LORD thy God will hold thy right hand, saying unto thee, Fear not; I will help thee.",
            topic = VerseTopic.COURAGE
        ),
        Verse(
            id = 200,
            reference = "Daniel 10:19",
            book = "Daniel",
            text = "O man greatly beloved, fear not: peace be unto thee, be strong, yea, be strong.",
            topic = VerseTopic.COURAGE
        )
    )

    private val verseById: Map<Int, Verse> = allVerses.associateBy { it.id }

    val readyMadeWallpapers: List<ReadyMadeWallpaper> = listOf(
        ReadyMadeWallpaper(1, "Good Shepherd", 45, WallpaperPattern.DOUBLE_FRAME, WallpaperBackground.JESUS_SHEPHERD),
        ReadyMadeWallpaper(2, "Sacred Light", 8, WallpaperPattern.MINIMAL_RULE, WallpaperBackground.JESUS_LIGHT),
        ReadyMadeWallpaper(3, "Golden Sunrise", 1, WallpaperPattern.SUNBURST_TOP, WallpaperBackground.SCENIC_SUNRISE),
        ReadyMadeWallpaper(4, "Still Waters", 46, WallpaperPattern.DOUBLE_FRAME, WallpaperBackground.SCENIC_WATERS),
        ReadyMadeWallpaper(5, "Starry Sanctuary", 17, WallpaperPattern.ARCHED_SANCTUARY, WallpaperBackground.SCENIC_NIGHT),
        ReadyMadeWallpaper(6, "Golden Cedars", 15, WallpaperPattern.DOUBLE_FRAME, WallpaperBackground.ART_CEDARS),
        ReadyMadeWallpaper(7, "Desert Stars", 26, WallpaperPattern.ARCHED_SANCTUARY, WallpaperBackground.ART_DESERT_STARS),
        ReadyMadeWallpaper(8, "Olive Hills", 35, WallpaperPattern.BOTANICAL_ARC, WallpaperBackground.ART_OLIVE_HILLS),
        ReadyMadeWallpaper(9, "Mountain Rays", 62, WallpaperPattern.SUNBURST_TOP, WallpaperBackground.ART_MOUNTAIN_LIGHT),
        ReadyMadeWallpaper(10, "Valley Stream", 51, WallpaperPattern.MINIMAL_RULE, WallpaperBackground.ART_VALLEY_STREAM),
        ReadyMadeWallpaper(11, "Ocean Dawn", 2, WallpaperPattern.DOUBLE_FRAME, WallpaperBackground.ART_OCEAN_DAWN),
        ReadyMadeWallpaper(12, "Autumn Path", 41, WallpaperPattern.CORNER_FLOURISH, WallpaperBackground.ART_AUTUMN_PATH),
        ReadyMadeWallpaper(13, "Emerald Falls", 60, WallpaperPattern.BOTANICAL_ARC, WallpaperBackground.ART_WATERFALL_MIST),
        ReadyMadeWallpaper(14, "Golden Harvest", 58, WallpaperPattern.SUNBURST_TOP, WallpaperBackground.ART_WHEAT_FIELD),
        ReadyMadeWallpaper(15, "Alpine Glow", 64, WallpaperPattern.ARCHED_SANCTUARY, WallpaperBackground.ART_SNOWY_SANCTUARY),
        ReadyMadeWallpaper(16, "Sanctuary Arch", 73, WallpaperPattern.DOUBLE_FRAME, WallpaperBackground.ART_STONE_ARCH),
        ReadyMadeWallpaper(17, "Meadow Clouds", 81, WallpaperPattern.MINIMAL_RULE, WallpaperBackground.ART_MEADOW_CLOUDS),
        ReadyMadeWallpaper(18, "Peaceful Rest", 104, WallpaperPattern.DOUBLE_FRAME, WallpaperBackground.JESUS_SHEPHERD),
        ReadyMadeWallpaper(19, "Morning Joy", 121, WallpaperPattern.SUNBURST_TOP, WallpaperBackground.ART_OLIVE_HILLS),
        ReadyMadeWallpaper(20, "Strong Tower", 97, WallpaperPattern.CORNER_FLOURISH, WallpaperBackground.ART_MOUNTAIN_LIGHT),
        ReadyMadeWallpaper(21, "Path of Life", 137, WallpaperPattern.MINIMAL_RULE, WallpaperBackground.ART_VALLEY_STREAM),
        ReadyMadeWallpaper(22, "Quiet Refuge", 151, WallpaperPattern.ARCHED_SANCTUARY, WallpaperBackground.JESUS_LIGHT),
        ReadyMadeWallpaper(23, "Grateful Heart", 171, WallpaperPattern.BOTANICAL_ARC, WallpaperBackground.ART_WHEAT_FIELD),
        ReadyMadeWallpaper(24, "Steadfast Courage", 189, WallpaperPattern.DOUBLE_FRAME, WallpaperBackground.ART_DESERT_STARS)
    )

    fun getVerseById(id: Int): Verse = verseById[id] ?: allVerses.first()

    fun getVerseForDate(date: LocalDate = LocalDate.now()): Verse {
        val epochDay = date.toEpochDay()
        val index = Math.floorMod(epochDay, allVerses.size.toLong()).toInt()
        return allVerses[index]
    }

    fun getPastSevenDays(today: LocalDate = LocalDate.now()): List<Pair<LocalDate, Verse>> {
        return (0L..6L).map { offset ->
            val date = today.minusDays(offset)
            date to getVerseForDate(date)
        }
    }

    fun searchAndFilter(query: String, topic: VerseTopic?): List<Verse> {
        val trimmed = query.trim().lowercase()
        return allVerses.filter { verse ->
            val matchesTopic = topic == null || verse.topic == topic
            val matchesQuery = trimmed.isEmpty() ||
                verse.text.lowercase().contains(trimmed) ||
                verse.reference.lowercase().contains(trimmed) ||
                verse.book.lowercase().contains(trimmed) ||
                verse.topic.displayName.lowercase().contains(trimmed)
            matchesTopic && matchesQuery
        }
    }
}