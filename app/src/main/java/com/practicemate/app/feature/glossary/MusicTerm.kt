package com.practicemate.app.feature.glossary

enum class TermCategory(val label: String) {
    TEMPO("速度"),
    DYNAMICS("力度"),
    EXPRESSION("表情"),
    TECHNIQUE("演奏法"),
    STRUCTURE("曲式标记"),
}

data class MusicTerm(
    val term: String,
    val meaning: String,
    val description: String,
    val category: TermCategory,
)

object MusicTermRepository {
    val terms = listOf(
        MusicTerm("Largo", "广板", "宽广、庄严地，通常是很慢的速度。", TermCategory.TEMPO),
        MusicTerm("Lento", "慢板", "缓慢地，速度与广板接近。", TermCategory.TEMPO),
        MusicTerm("Adagio", "柔板", "从容、舒缓地演奏。", TermCategory.TEMPO),
        MusicTerm("Andante", "行板", "如行走般自然、平稳的速度。", TermCategory.TEMPO),
        MusicTerm("Moderato", "中板", "中等速度，不过快也不过慢。", TermCategory.TEMPO),
        MusicTerm("Allegretto", "小快板", "比快板稍慢，通常轻快而有活力。", TermCategory.TEMPO),
        MusicTerm("Allegro", "快板", "快速、活泼地演奏。", TermCategory.TEMPO),
        MusicTerm("Vivace", "活板", "活跃、轻快而富有生命力。", TermCategory.TEMPO),
        MusicTerm("Presto", "急板", "非常快速地演奏。", TermCategory.TEMPO),
        MusicTerm("Prestissimo", "最急板", "尽可能快速，是最急促的速度标记之一。", TermCategory.TEMPO),
        MusicTerm("Ritardando (rit.)", "渐慢", "逐渐放慢速度。", TermCategory.TEMPO),
        MusicTerm("Rallentando (rall.)", "渐慢", "逐渐变慢，常带有逐渐放宽的感觉。", TermCategory.TEMPO),
        MusicTerm("Accelerando (accel.)", "渐快", "逐渐加快速度。", TermCategory.TEMPO),
        MusicTerm("A tempo", "回原速", "恢复到之前的基本速度。", TermCategory.TEMPO),
        MusicTerm("Tempo rubato", "自由速度", "在不破坏整体脉动的前提下灵活伸缩速度。", TermCategory.TEMPO),

        MusicTerm("Pianissimo (pp)", "很弱", "以非常轻柔的力度演奏。", TermCategory.DYNAMICS),
        MusicTerm("Piano (p)", "弱", "以轻柔的力度演奏。", TermCategory.DYNAMICS),
        MusicTerm("Mezzo piano (mp)", "中弱", "力度介于弱与中强之间，偏弱。", TermCategory.DYNAMICS),
        MusicTerm("Mezzo forte (mf)", "中强", "力度介于中弱与强之间，偏强。", TermCategory.DYNAMICS),
        MusicTerm("Forte (f)", "强", "以响亮、有力的力度演奏。", TermCategory.DYNAMICS),
        MusicTerm("Fortissimo (ff)", "很强", "以非常响亮、强烈的力度演奏。", TermCategory.DYNAMICS),
        MusicTerm("Crescendo (cresc.)", "渐强", "让音量逐渐增大。", TermCategory.DYNAMICS),
        MusicTerm("Diminuendo (dim.)", "渐弱", "让音量逐渐减小。", TermCategory.DYNAMICS),
        MusicTerm("Sforzando (sfz)", "突强", "对当前音或和弦作突然、有力的强调。", TermCategory.DYNAMICS),

        MusicTerm("Dolce", "甜美地", "以柔和、甜美的音色演奏。", TermCategory.EXPRESSION),
        MusicTerm("Cantabile", "如歌地", "像歌唱一样连贯、富有旋律感。", TermCategory.EXPRESSION),
        MusicTerm("Espressivo", "富有表情地", "加强情感和音乐表现。", TermCategory.EXPRESSION),
        MusicTerm("Con brio", "有精神地", "以充满活力和光彩的方式演奏。", TermCategory.EXPRESSION),
        MusicTerm("Grazioso", "优雅地", "以轻盈、优美的方式演奏。", TermCategory.EXPRESSION),
        MusicTerm("Maestoso", "庄严地", "以宏伟、庄重的气质演奏。", TermCategory.EXPRESSION),
        MusicTerm("Sostenuto", "持续地", "充分保持音值，使乐句从容连贯。", TermCategory.EXPRESSION),
        MusicTerm("Agitato", "激动地", "以不安、激动而紧张的情绪演奏。", TermCategory.EXPRESSION),

        MusicTerm("Legato", "连奏", "音与音平滑连接，避免明显间断。", TermCategory.TECHNIQUE),
        MusicTerm("Staccato", "断奏", "缩短音的实际时值，使音与音分离。", TermCategory.TECHNIQUE),
        MusicTerm("Tenuto", "保持音", "充分保持该音的时值，有时略作强调。", TermCategory.TECHNIQUE),
        MusicTerm("Marcato", "着重地", "清楚、有力地强调每个标记的音。", TermCategory.TECHNIQUE),
        MusicTerm("Pizzicato", "拨弦", "弦乐器用手指拨动琴弦。", TermCategory.TECHNIQUE),
        MusicTerm("Arco", "用弓", "弦乐器结束拨弦，恢复使用琴弓。", TermCategory.TECHNIQUE),
        MusicTerm("Tremolo", "震音", "快速重复同一音，或在两个音之间快速交替。", TermCategory.TECHNIQUE),
        MusicTerm("Glissando", "滑奏", "在两个音高之间连续滑过中间音。", TermCategory.TECHNIQUE),
        MusicTerm("Portamento", "滑音", "带表现力地从一个音滑向另一个音。", TermCategory.TECHNIQUE),
        MusicTerm("Fermata", "延长记号", "将音符或休止符延长，实际长度由演奏者决定。", TermCategory.TECHNIQUE),

        MusicTerm("Da Capo (D.C.)", "从头反复", "回到乐曲开头继续演奏。", TermCategory.STRUCTURE),
        MusicTerm("Dal Segno (D.S.)", "从记号处反复", "回到 Segno 记号处继续演奏。", TermCategory.STRUCTURE),
        MusicTerm("Fine", "结束", "演奏到此处结束，常与反复指示配合。", TermCategory.STRUCTURE),
        MusicTerm("Coda", "尾声", "跳转到尾声段落的标记。", TermCategory.STRUCTURE),
        MusicTerm("D.C. al Fine", "从头反复至结束", "回到开头，并在 Fine 处结束。", TermCategory.STRUCTURE),
        MusicTerm("D.S. al Coda", "从记号反复至尾声", "回到 Segno，演奏到 To Coda 后跳至 Coda。", TermCategory.STRUCTURE),
    )
}

