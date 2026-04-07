package com.example.novel.config;

import com.example.novel.domain.AuthorProfile;
import com.example.novel.domain.AuthorProfileStatus;
import com.example.novel.domain.Category;
import com.example.novel.domain.Chapter;
import com.example.novel.domain.Comment;
import com.example.novel.domain.ContentAuditStatus;
import com.example.novel.domain.News;
import com.example.novel.domain.NewsStatus;
import com.example.novel.domain.Novel;
import com.example.novel.domain.NovelStatus;
import com.example.novel.domain.Role;
import com.example.novel.domain.SiteBanner;
import com.example.novel.domain.Tag;
import com.example.novel.domain.User;
import com.example.novel.repository.AuthorProfileRepository;
import com.example.novel.repository.CategoryRepository;
import com.example.novel.repository.ChapterRepository;
import com.example.novel.repository.CommentRepository;
import com.example.novel.repository.NewsRepository;
import com.example.novel.repository.NovelRepository;
import com.example.novel.repository.SiteBannerRepository;
import com.example.novel.repository.TagRepository;
import com.example.novel.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Configuration
public class BootstrapDataRunner {

    private record SeedChapter(int index, String title, String content, boolean vip, int coinPrice) {
    }

    /**
     * 保存已上架作品及章节，并汇总字数（用于空库初次演示数据）。
     */
    private static Novel seedNovel(
            NovelRepository novelRepository,
            ChapterRepository chapterRepository,
            User author,
            Category category,
            Instant now,
            String title,
            String intro,
            String picsumSeed,
            NovelStatus status,
            long visitCount,
            int recommendScore,
            Tag[] tags,
            SeedChapter... chapters
    ) {
        Novel n = novelRepository.save(Novel.builder()
                .title(title)
                .author(author)
                .category(category)
                .coverUrl("https://picsum.photos/seed/" + picsumSeed + "/320/420")
                .intro(intro)
                .status(status)
                .wordCount(0)
                .visitCount(visitCount)
                .recommendScore(recommendScore)
                .auditStatus(ContentAuditStatus.APPROVED)
                .createdAt(now)
                .updatedAt(now)
                .build());
        Set<Tag> uniq = new LinkedHashSet<>();
        for (Tag t : tags) {
            if (t != null) {
                uniq.add(t);
            }
        }
        n.getTags().addAll(uniq);
        novelRepository.save(n);
        int words = 0;
        for (SeedChapter ch : chapters) {
            chapterRepository.save(Chapter.builder()
                    .novel(n)
                    .title(ch.title())
                    .chapterIndex(ch.index())
                    .content(ch.content())
                    .vip(ch.vip())
                    .coinPrice(ch.coinPrice())
                    .publishAt(now)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .build());
            words += Objects.toString(ch.content(), "").length();
        }
        n.setWordCount(words);
        novelRepository.save(n);
        return n;
    }

    /**
     * 首批扩展书库（16 本，含章节与标签），空库与其它入口共用。
     */
    private static void appendExtendedCatalog(
            NovelRepository novelRepository,
            ChapterRepository chapterRepository,
            User author,
            Category fantasy,
            Category urban,
            Category sciFi,
            Category wuxia,
            Tag tHot,
            Tag tXuan,
            Tag tRom,
            Tag tSci,
            Tag tWux,
            Tag tSusp,
            Tag tGame,
            Tag tHist,
            Instant now
    ) {
        seedNovel(novelRepository, chapterRepository, author, urban, now,
                "云端诊所",
                "未来都市里，一家只接诊“信息症”的私人诊所，医生用双手读取记忆碎片——直到某位患者脑中的画面与一桩旧案重合。",
                "n5", NovelStatus.SERIALIZING, 4100, 86,
                new Tag[]{tSci, tSusp},
                new SeedChapter(1, "第一章 挂号单上没有名字",
                        "候诊区的全息屏滚动着乱码般的词条，护士递来的平板里，病历栏一片空白。\n只有一行手写体：请别记住我的脸。\n",
                        false, 0),
                new SeedChapter(2, "第二章 记忆像雾",
                        "他把感应贴片贴上对方太阳穴，视界里涌出灰白色的噪点。有人在远处喊了一声代号，回声被剪断了。\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, fantasy, now,
                "旧日电台",
                "大学生兼职深夜档电台，意外收到来自二十年前的来电频率；台本上的故事开始一件件在现实应验。",
                "n6", NovelStatus.FINISHED, 7600, 90,
                new Tag[]{tSusp, tHot},
                new SeedChapter(1, "楔子 零点档",
                        "调音台红灯亮起，耳机里先有三十秒沙沙声，才传来女声问：你还记得那座桥吗？\n",
                        false, 0),
                new SeedChapter(2, "第一章 回声列表",
                        "导播间的咖啡已经凉透，他盯着Playlist里多出来的一条音频，创建时间显示为1999年。\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, sciFi, now,
                "机械之心",
                "退役维和机甲的“伦理核心”被非法拍卖，前工程师女扮男装潜入拍卖行，却发现 bid 最高者是她以为早已牺牲的旧友。",
                "n7", NovelStatus.SERIALIZING, 2800, 83,
                new Tag[]{tSci, tRom},
                new SeedChapter(1, "序章 停机坪的雨",
                        "除锈剂的味道混着机油。她扣上工装帽，扫描仪扫过胸牌——姓名栏跳成绿灯：通过。\n",
                        false, 0),
                new SeedChapter(2, "第一章 拍品代号 M-7",
                        "红丝绒揭开，玻璃罩里是空荡荡的凹槽。主持人在微笑：各位，货在各位的终端里。\n",
                        true, 12));

        seedNovel(novelRepository, chapterRepository, author, wuxia, now,
                "长安十二笺",
                "十二封无署名的血色信笺在长安十二坊接力流转，捕快与琴师被迫同行，每一笺都指向上一年同月同日的一桩冤案。",
                "n8", NovelStatus.SERIALIZING, 6100, 92,
                new Tag[]{tWux, tHist},
                new SeedChapter(1, "寅时 朱雀桥头",
                        "潮声未起，桥洞下搁着一只漆盒，里头信纸薄如蝉翼，墨是陈年人血般的暗赭。\n",
                        false, 0),
                new SeedChapter(2, "卯时 平康里",
                        "琵琶骤停，满楼客人忘了呼吸。琴师抬眼：下一张笺，在各位的袖中。\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, urban, now,
                "海雾灯塔",
                "离岛守塔人接到航运公司停薪通知的最后一周，雾笛每夜多响一次；老海图上用铅笔标出的航线，与三十年的失踪记录逐条重合。",
                "n9", NovelStatus.FINISHED, 5500, 87,
                new Tag[]{tSusp, tRom},
                new SeedChapter(1, "第一章 雾色工资条",
                        "信封里躺着最后一张支票，背后有人铅笔写着别点灯。\n",
                        false, 0),
                new SeedChapter(2, "第二章 雾笛多一声",
                        "他数着间隔，第十二分钟，汽笛又响了。海面上什么也没有。\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, fantasy, now,
                "算法修仙指南",
                "穿越者带了一个本地 IDE，却发现此界灵气流转可被抽象成图论；少年一边炼丹一边提交“天道补丁”，直到有一天评测机亮了红灯。",
                "n10", NovelStatus.SERIALIZING, 8900, 94,
                new Tag[]{tXuan, tSci, tHot},
                new SeedChapter(1, "第一章 Hello, 灵根",
                        "console 里弹出警告：灵气泄漏在第三经脉，建议回滚到筑基前快照。\n",
                        false, 0),
                new SeedChapter(2, "第二章 Code Review",
                        "长老抚须：你这符箓缩进不对，心魔会在 else 分支等你。\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, urban, now,
                "逆风公关部",
                "顶流艺人塌房当晚，小型公关公司接下逆袭单；女总监在十二小时内同时对抗热搜算法、对家资本与经纪人背后的家族信托。",
                "n11", NovelStatus.SERIALIZING, 7200, 85,
                new Tag[]{tRom, tHot},
                new SeedChapter(1, "第一章 凌晨两点十七",
                        "微博服务器在抖。她把三块屏并成时间线，红色节点像溃堤。\n",
                        false, 0),
                new SeedChapter(2, "第二章 声明模板已损坏",
                        "律师函草稿第七版被群发前一秒，客户发来语音：别发了，我认罪。\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, wuxia, now,
                "琥珀纪年",
                "江湖传言琥珀可封记忆，封得越久，色泽越深。女镖师押送一箱“空琥珀”进京，路上每一站都有人认她做故人。",
                "n12", NovelStatus.FINISHED, 4800, 89,
                new Tag[]{tWux, tXuan},
                new SeedChapter(1, "第一章 镖旗向北",
                        "马车颠簸，箱中无声。她知道里头不是珠宝，是某个人忘了自己活着的理由。\n",
                        false, 0),
                new SeedChapter(2, "第二章 琥珀裂开一条缝",
                        "指缝漏出极淡的香，像童年灶台上的粥气。她突然落泪，不知为谁。\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, urban, now,
                "地铁末班车传说",
                "都市怪谈合集体式长篇：不同线路的末班车上，乘客互不相识，却在出站后发现手机里多了一张合照。",
                "n13", NovelStatus.SERIALIZING, 9300, 88,
                new Tag[]{tSusp, tHot},
                new SeedChapter(1, "一号线 最后三分钟",
                        "车门警示音响到第七遍，灯忽然全灭。有人低声说：这趟车送活人回家，也送迷路的回去。\n",
                        false, 0),
                new SeedChapter(2, "二号线 对称站台",
                        "他在对面的玻璃里看见自己迟了半步，列车却已经开走了。\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, urban, now,
                "龙套演员的修养",
                "群演十年，他在一部古装大戏里演了第七次“死在主角剑下的士兵”；杀青宴上导演醉倒：你每次倒下角度都一样，你是不是练过？",
                "n14", NovelStatus.SERIALIZING, 3400, 81,
                new Tag[]{tRom, tGame},
                new SeedChapter(1, "第一章 第七次倒地",
                        "威亚松开的瞬间，他顺势拧腰，血浆包在第三肋骨处炸开——和分镜图毫米不差。\n",
                        false, 0),
                new SeedChapter(2, "第二章 替身合同",
                        "副导演递来一份保密协议：下场戏，你替他真跳。薪酬栏写着离谱的数字。\n",
                        true, 5));

        seedNovel(novelRepository, chapterRepository, author, wuxia, now,
                "雾港谍影",
                "民国租界，双面译员在电报房与戏院之间替组织传递密文；名伶的唱腔里藏着一组会变动的波长。",
                "n15", NovelStatus.FINISHED, 5100, 87,
                new Tag[]{tHist, tSusp},
                new SeedChapter(1, "第一章 戏台第三盏灯",
                        "灯亮起时，她水袖里落下一张薄纸，纸上是今夜潮汐表。\n",
                        false, 0),
                new SeedChapter(2, "第二章 译错一个词",
                        "他指尖发抖。错的那一处，足够让整条线上的人消失。\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, fantasy, now,
                "代码与魔法",
                "学院派奇幻：术式即 DSL，法杖是编译器。天才留级生因一行死循环被全校通报，却因此打开了禁书库底层接口。",
                "n16", NovelStatus.SERIALIZING, 6700, 91,
                new Tag[]{tXuan, tSci},
                new SeedChapter(1, "第一章 递归诅咒",
                        "黑板上式子自我调用第十三次时，粉笔灰凝成了细小的门。\n",
                        false, 0),
                new SeedChapter(2, "第二章 助教的眼神",
                        "她说：你不是写错，是写对了——对到系统容不下。\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, urban, now,
                "夏日重现之后",
                "青梅竹马在海边小镇重逢，男方记得一场未曾发生的盛夏雷击，女方手机相册里有两人少年时的合影——可他们分明今年才相识。",
                "n17", NovelStatus.SERIALIZING, 4500, 84,
                new Tag[]{tRom, tSusp},
                new SeedChapter(1, "第一章 潮水线",
                        "礁石上的刻痕还在，却比记忆中年轮多了三圈。\n",
                        false, 0),
                new SeedChapter(2, "第二章 雷声的时差",
                        "闪电落地前两秒，他先捂住了她的耳朵。她问：你怎么知道会有雷？\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, sciFi, now,
                "铁道枕木下的春天",
                "废土后文明沿旧铁路线迁徙，蒸汽与太阳能混动的列车是移动城邦。少女在检修车厢下发现一株会发光的野花。",
                "n18", NovelStatus.SERIALIZING, 3600, 82,
                new Tag[]{tSci, tRom},
                new SeedChapter(1, "第一章 出站风速七米",
                        "帆布猎猎作响，锅炉工往炉膛里丢了一把干花，说是老家习俗。\n",
                        false, 0),
                new SeedChapter(2, "第二章 电路里的花粉",
                        "技师骂骂咧咧拆继电器，触点里嵌着细碎金粉，像某种孢子的壳。\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, fantasy, now,
                "剑冢管理员",
                "守墓人一脉世代看管万剑沉眠之地，新传人上任首日，剑冢中央多了一口空坑——像是某把剑自己站起身走了。",
                "n19", NovelStatus.SERIALIZING, 8200, 93,
                new Tag[]{tXuan, tWux, tHot},
                new SeedChapter(1, "第一章 清点",
                        "玉册翻到末页，缺号在正中。师父的批注只有四个字：别说梦话。\n",
                        false, 0),
                new SeedChapter(2, "第二章 空坑有锈味",
                        "他舀了一抔土，掌心发烫，像握过刚锻造出炉的胚。\n",
                        false, 0));

        seedNovel(novelRepository, chapterRepository, author, sciFi, now,
                "量子情书",
                "星际邮政试点“量子延迟拆信”服务，情侣约定五十年后再读对方实体信；系统故障导致信在三十年前被错误投递，引发一场跨星域的追责诉讼。",
                "n20", NovelStatus.FINISHED, 5900, 86,
                new Tag[]{tSci, tRom},
                new SeedChapter(1, "卷首语 尚未抵达",
                        "信封封蜡印着双螺旋，邮戳时间是负数。\n",
                        false, 0),
                new SeedChapter(2, "第一章 法庭上的延迟",
                        "法官敲下法槌：根据相对论，这段感情在先于存在之前就已违约。\n",
                        false, 0));
    }

    @Bean
    CommandLineRunner seed(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            NovelRepository novelRepository,
            ChapterRepository chapterRepository,
            NewsRepository newsRepository,
            CommentRepository commentRepository,
            TagRepository tagRepository,
            AuthorProfileRepository authorProfileRepository,
            SiteBannerRepository siteBannerRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }
            Instant now = Instant.now();
            userRepository.save(User.builder()
                    .username("admin")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .email("admin@novel.local")
                    .nickname("平台管理员")
                    .role(Role.ADMIN)
                    .coinBalance(new BigDecimal("10000"))
                    .createdAt(now)
                    .build());
            User author = userRepository.save(User.builder()
                    .username("author")
                    .passwordHash(passwordEncoder.encode("author123"))
                    .email("author@novel.local")
                    .nickname("墨染青山")
                    .role(Role.AUTHOR)
                    .coinBalance(BigDecimal.ZERO)
                    .createdAt(now)
                    .build());
            authorProfileRepository.save(AuthorProfile.builder()
                    .user(author)
                    .penName("墨染青山")
                    .status(AuthorProfileStatus.ACTIVE)
                    .createdAt(now)
                    .build());
            User reader = userRepository.save(User.builder()
                    .username("reader")
                    .passwordHash(passwordEncoder.encode("reader123"))
                    .email("reader@novel.local")
                    .nickname("书友小明")
                    .role(Role.READER)
                    .coinBalance(new BigDecimal("500"))
                    .createdAt(now)
                    .build());
            userRepository.save(User.builder()
                    .username("qingyun")
                    .passwordHash(passwordEncoder.encode("reader123"))
                    .email("qingyun@novel.local")
                    .nickname("青云一笑")
                    .role(Role.READER)
                    .coinBalance(new BigDecimal("120"))
                    .createdAt(now)
                    .build());

            Category fantasy = categoryRepository.save(Category.builder().name("玄幻小说").sortOrder(1).build());
            Category urban = categoryRepository.save(Category.builder().name("都市言情").sortOrder(2).build());
            Category sciFi = categoryRepository.save(Category.builder().name("科幻未来").sortOrder(3).build());
            Category wuxia = categoryRepository.save(Category.builder().name("武侠仙侠").sortOrder(4).build());

            Tag tHot = tagRepository.save(Tag.builder().name("热销").build());
            Tag tXuan = tagRepository.save(Tag.builder().name("玄幻").build());
            Tag tRom = tagRepository.save(Tag.builder().name("言情").build());
            Tag tSci = tagRepository.save(Tag.builder().name("科幻").build());
            Tag tWux = tagRepository.save(Tag.builder().name("武侠").build());
            Tag tSusp = tagRepository.save(Tag.builder().name("悬疑").build());
            Tag tGame = tagRepository.save(Tag.builder().name("游戏").build());
            Tag tHist = tagRepository.save(Tag.builder().name("历史").build());

            Novel n1 = novelRepository.save(Novel.builder()
                    .title("星河剑神")
                    .author(author)
                    .category(fantasy)
                    .coverUrl("https://picsum.photos/seed/n1/320/420")
                    .intro("一位边陲少年偶得古剑印记，踏上了横扫星河的修行之路。热血、成长与抉择交织，剑指长生之门。")
                    .status(NovelStatus.SERIALIZING)
                    .wordCount(0)
                    .visitCount(1200)
                    .recommendScore(95)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .createdAt(now)
                    .updatedAt(now)
                    .build());
            n1.getTags().add(tHot);
            n1.getTags().add(tXuan);
            novelRepository.save(n1);

            String body1 = "章节正文示例：剑鸣如龙，少年抬头望向夜空。远天的流星划过，仿佛预兆着即将到来的风暴。\n\n"
                    + "（本章节为演示数据，数据存储于 MySQL。作家可在后台继续追加章节。）\n";
            chapterRepository.save(Chapter.builder()
                    .novel(n1)
                    .title("第一章 剑痕")
                    .chapterIndex(1)
                    .content(body1)
                    .vip(false)
                    .coinPrice(0)
                    .publishAt(now)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .build());
            chapterRepository.save(Chapter.builder()
                    .novel(n1)
                    .title("第二章 星院试炼")
                    .chapterIndex(2)
                    .content("星院外门试炼开启，少年持剑立于万人之中。石台上光影交错，一道道阵纹如水波荡漾。\n")
                    .vip(true)
                    .coinPrice(10)
                    .publishAt(now)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .build());
            chapterRepository.save(Chapter.builder()
                    .novel(n1)
                    .title("第三章 夜访藏经阁")
                    .chapterIndex(3)
                    .content("月色如练，少年潜入藏经阁第三层。尘封的玉简泛起微光，一段失落的剑诀若隐若现……\n")
                    .vip(false)
                    .coinPrice(0)
                    .publishAt(now)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .build());
            int n1Words = body1.length() + 120;
            n1.setWordCount(n1Words);
            novelRepository.save(n1);

            Novel n2 = novelRepository.save(Novel.builder()
                    .title("霓虹之城")
                    .author(author)
                    .category(urban)
                    .coverUrl("https://picsum.photos/seed/n2/320/420")
                    .intro("赛博都市里的私家侦探，接手一桩看似普通的失踪案，却扯出企业联盟与地下网络的暗战。")
                    .status(NovelStatus.FINISHED)
                    .wordCount(0)
                    .visitCount(8600)
                    .recommendScore(88)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .createdAt(now)
                    .updatedAt(now)
                    .build());
            n2.getTags().add(tHot);
            n2.getTags().add(tRom);
            novelRepository.save(n2);
            String n2c1 = "雨刷在挡风玻璃上划出节奏的弧线，车窗外霓虹倒映成破碎的河流。\n"
                    + "对讲机里传来调度台断断续续的声音：\"目标最后出现在第七港区……\"\n";
            chapterRepository.save(Chapter.builder()
                    .novel(n2)
                    .title("序章 雨夜")
                    .chapterIndex(1)
                    .content(n2c1)
                    .vip(false)
                    .coinPrice(0)
                    .publishAt(now)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .build());
            chapterRepository.save(Chapter.builder()
                    .novel(n2)
                    .title("第一章 委托")
                    .chapterIndex(2)
                    .content("事务所的门铃响起，来客披着湿透的风衣，手套指尖还沾着盐粒般的雨渍。\n")
                    .vip(false)
                    .coinPrice(0)
                    .publishAt(now)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .build());
            n2.setWordCount(n2c1.length() + 80);
            novelRepository.save(n2);

            Novel n3 = novelRepository.save(Novel.builder()
                    .title("长生图录")
                    .author(author)
                    .category(wuxia)
                    .coverUrl("https://picsum.photos/seed/n3/320/420")
                    .intro("一卷残图，牵动江湖与庙堂的博弈。少年为寻家国真相，走入刀光与谜局更深的迷雾。")
                    .status(NovelStatus.SERIALIZING)
                    .wordCount(0)
                    .visitCount(5400)
                    .recommendScore(91)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .createdAt(now)
                    .updatedAt(now)
                    .build());
            n3.getTags().add(tWux);
            n3.getTags().add(tXuan);
            novelRepository.save(n3);
            String n3b = "北风过雁门关，驿马踏着残雪。少年握紧怀中的羊皮卷，耳边仍回荡着师父临终前的低语。\n";
            chapterRepository.save(Chapter.builder()
                    .novel(n3)
                    .title("楔子 雁门雪")
                    .chapterIndex(1)
                    .content(n3b)
                    .vip(false)
                    .coinPrice(0)
                    .publishAt(now)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .build());
            chapterRepository.save(Chapter.builder()
                    .novel(n3)
                    .title("第一章 黑市帖")
                    .chapterIndex(2)
                    .content("洛城黑市灯火如昼，悬赏令贴满廊柱。有人以千金求一幅人像，却并不许画师抬头。\n")
                    .vip(true)
                    .coinPrice(8)
                    .publishAt(now)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .build());
            n3.setWordCount(n3b.length() + 90);
            novelRepository.save(n3);

            Novel n4 = novelRepository.save(Novel.builder()
                    .title("深空邮差")
                    .author(author)
                    .category(sciFi)
                    .coverUrl("https://picsum.photos/seed/n4/320/420")
                    .intro("跃迁网络里的信使从不问包裹里是什么——直到一票货物让整条航线同时失联。")
                    .status(NovelStatus.SERIALIZING)
                    .wordCount(0)
                    .visitCount(3200)
                    .recommendScore(84)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .createdAt(now)
                    .updatedAt(now)
                    .build());
            n4.getTags().add(tSci);
            n4.getTags().add(tHot);
            novelRepository.save(n4);
            String n4b = "舱壁外是寂静的星尘海。通讯阵列忽然蜂鸣，加密信道跳出一行短讯息：别打开封条。\n";
            chapterRepository.save(Chapter.builder()
                    .novel(n4)
                    .title("第〇章 静默航线")
                    .chapterIndex(1)
                    .content(n4b)
                    .vip(false)
                    .coinPrice(0)
                    .publishAt(now)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .build());
            chapterRepository.save(Chapter.builder()
                    .novel(n4)
                    .title("第一章 封条之下")
                    .chapterIndex(2)
                    .content("冷柜起霜，封装条码在扫描仪下碎成乱码。领航员的手停在离箱体三厘米处。\n")
                    .vip(false)
                    .coinPrice(0)
                    .publishAt(now)
                    .auditStatus(ContentAuditStatus.APPROVED)
                    .build());
            n4.setWordCount(n4b.length() + 70);
            novelRepository.save(n4);

            appendExtendedCatalog(
                    novelRepository,
                    chapterRepository,
                    author,
                    fantasy,
                    urban,
                    sciFi,
                    wuxia,
                    tHot,
                    tXuan,
                    tRom,
                    tSci,
                    tWux,
                    tSusp,
                    tGame,
                    tHist,
                    now);

            commentRepository.save(Comment.builder()
                    .novel(n1)
                    .user(reader)
                    .content("开篇氛围很抓人，期待主角进星院后的展开！")
                    .parent(null)
                    .createdAt(now)
                    .build());
            commentRepository.save(Comment.builder()
                    .novel(n1)
                    .user(reader)
                    .content("第二章 VIP 定价演示，前端可直接阅读正文，上线时可接解锁逻辑。")
                    .parent(null)
                    .createdAt(now)
                    .build());
            commentRepository.save(Comment.builder()
                    .novel(n3)
                    .user(reader)
                    .content("武侠味很足，楔子有电影感。")
                    .parent(null)
                    .createdAt(now)
                    .build());

            newsRepository.save(News.builder()
                    .title("欢迎使用 Novel 演示站（MySQL 版）")
                    .summary("本项目默认使用 MySQL 持久化。提供推荐、排行榜、检索、阅读、评论、会员充值、作家与平台后台等演示能力。")
                    .content("<p>后端默认配置见 <code>application-mysql.properties</code>，请先执行 <code>scripts/create-database.sql</code> 创建数据库。</p>"
                            + "<p>默认账号：<b>admin / admin123</b>，<b>author / author123</b>，<b>reader / reader123</b>。</p>")
                    .status(NewsStatus.PUBLISHED)
                    .publishedAt(now)
                    .build());
            newsRepository.save(News.builder()
                    .title("作家福利：连载激励计划说明")
                    .summary("demo 资讯：正式环境可接入运营配置与富文本后台。")
                    .content("<p>本条目为演示新闻数据。可扩展栏目、定时发布与审核流。</p>")
                    .status(NewsStatus.PUBLISHED)
                    .publishedAt(now)
                    .build());
            newsRepository.save(News.builder()
                    .title("平台维护公告（示例）")
                    .summary("凌晨 2:00–4:00 演练备份，不影响已缓存章节阅读。")
                    .content("<p>演示文案：生产环境请接入真实公告与订阅推送。</p>")
                    .status(NewsStatus.PUBLISHED)
                    .publishedAt(now)
                    .build());

            siteBannerRepository.save(SiteBanner.builder()
                    .imageUrl("https://picsum.photos/seed/banner1/1200/360")
                    .linkUrl("/search?tagId=" + tHot.getId())
                    .title("精品原创 · 标签找书")
                    .sortOrder(1)
                    .enabled(true)
                    .build());
            siteBannerRepository.save(SiteBanner.builder()
                    .imageUrl("https://picsum.photos/seed/banner2/1200/360")
                    .linkUrl("/rank")
                    .title("本周热读榜")
                    .sortOrder(2)
                    .enabled(true)
                    .build());
        };
    }

    private static Category findCategoryByName(CategoryRepository categoryRepository, String name) {
        return categoryRepository.findAll().stream()
                .filter(c -> name.equals(c.getName()))
                .findFirst()
                .orElse(null);
    }

    private static Tag findOrCreateTag(TagRepository tagRepository, String name) {
        return tagRepository.findAll().stream()
                .filter(t -> name.equals(t.getName()))
                .findFirst()
                .orElseGet(() -> tagRepository.save(Tag.builder().name(name).build()));
    }

    /**
     * 旧库仅有 4 本演示书时，启动自动补齐扩展书目（幂等：以是否存在《云端诊所》为准）。
     */
    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    CommandLineRunner augmentCatalogForLegacyInstalls(
            UserRepository userRepository,
            NovelRepository novelRepository,
            CategoryRepository categoryRepository,
            ChapterRepository chapterRepository,
            TagRepository tagRepository
    ) {
        return args -> {
            if (novelRepository.existsByTitle("云端诊所")) {
                return;
            }
            User author = userRepository.findByUsername("author").orElse(null);
            if (author == null) {
                return;
            }
            Category fantasy = findCategoryByName(categoryRepository, "玄幻小说");
            Category urban = findCategoryByName(categoryRepository, "都市言情");
            Category sciFi = findCategoryByName(categoryRepository, "科幻未来");
            Category wuxia = findCategoryByName(categoryRepository, "武侠仙侠");
            if (fantasy == null || urban == null || sciFi == null || wuxia == null) {
                return;
            }
            Tag tHot = findOrCreateTag(tagRepository, "热销");
            Tag tXuan = findOrCreateTag(tagRepository, "玄幻");
            Tag tRom = findOrCreateTag(tagRepository, "言情");
            Tag tSci = findOrCreateTag(tagRepository, "科幻");
            Tag tWux = findOrCreateTag(tagRepository, "武侠");
            Tag tSusp = findOrCreateTag(tagRepository, "悬疑");
            Tag tGame = findOrCreateTag(tagRepository, "游戏");
            Tag tHist = findOrCreateTag(tagRepository, "历史");
            Instant now = Instant.now();
            appendExtendedCatalog(
                    novelRepository,
                    chapterRepository,
                    author,
                    fantasy,
                    urban,
                    sciFi,
                    wuxia,
                    tHot,
                    tXuan,
                    tRom,
                    tSci,
                    tWux,
                    tSusp,
                    tGame,
                    tHist,
                    now);
        };
    }
}
