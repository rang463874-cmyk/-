/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.DaoLoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.EnumSet;

/**
 * Xianxia: 선천운명 (innate fates), picked at the start of a run like Project Zomboid's traits (owner, Dec 10 2026).
 * 0.23.1 (owner, Dec 11 2026): the fates are the 선천운명 list of the ruliweb wiki page the owner gave (names and lines
 * as given, grades 회색..신(적색)), their stats mapped onto this game's numbers by `Stat`; the penalties are the page's
 * black fates plus Claude's genre-common ones. Good fates cost points by grade, penalties give points; the sum may not
 * go below zero. Fates of the same `pair` exclude each other. Added unchosen by initHero; the run's first turn opens
 * WndDestiny (XianxiaHooks.tick).
 */
public class Destiny extends Buff {

	/** points every hero starts with before any penalty fate */
	public static final int START_POINTS = 4;
	/** grade 6 = the penalty fates */
	public static final int GRADES = 7, PENALTY = 6;
	/** 역병: every this many turns the hero loses a tenth of the current HP */
	public static final int PLAGUE_EVERY = 400;

	/**
	 * What a fate's numbers mean here (wiki units -> game): 공격력 +2% weapon damage per point; 방어력 -2% damage taken
	 * per point (+3% when negative); 회심 N/2% chance of a x1.5 blow; 호심 -N/2% damage taken; X법 +N/2% damage with
	 * that weapon art and +2N% its exp (검법 sword, 도법/창법 weaponry, 권/장/지법 fists, 공격 거리 hidden weapons);
	 * 오성 +N/2% every art's exp; X영근 +N% efficiency of that element's spells (뇌 also metal, 수 also ice) and +N/4%
	 * meditation when the spirit root has it; 영력 +N/4% max qi; 행운 +N% gold; 수명/건강 +N/2% and 체력 +N/8% max HP;
	 * 이동속도 +N/2% speed; 각력 +N/10% evasion; 집중력 +N/10% accuracy; 정력 slower hunger; 기분 HP regen; 매력 shop
	 * prices -N/20%; 명성/정도/마도 starting faction contribution; 풍수 formation, 연단 alchemy/herbalism, 연기 talisman exp;
	 * 수위 meditation and kill exp; 영석 starting gold /5. The *P stats are plain percentages (penalties).
	 */
	public enum Stat {
		ATK, DEF, CRIT, GUARD, SWORD, BLADE, SPEAR, FIST, PALM, FINGER, ALL, RANGE, MOVEXP, SWORDEXP, WEAPEXP, WIS,
		FIRE, WATER, THUNDER, WIND, EARTH, WOOD, ALLROOT, OTHER, QI, LUCK, LIFE, HP, SPEED, FOOT, FOCUS, STAMINA, MOOD,
		CHARM, FAME, ORTHO, DEMON, GEO, PILL, FORGE, CULT, MARKET, STONES,
		DMGP, HPP, QIP, MEDP, KEXPP, ARTSP, TRIBP, GOLDP, HUNGERP, REGENP, SHOPP, TAKENP, EVAP, ACCP,
		PILL1, PILL2, PILL3, METHOD1, METHOD2, SPELL1, TREASURE, HEARTDEMON, PLAGUE, NOSCORE;

		static final Stat[] ROOTS = {FIRE, WATER, THUNDER, WIND, EARTH, WOOD};

		boolean root() { return ordinal() >= FIRE.ordinal() && ordinal() <= WOOD.ordinal(); }
		boolean special() { return ordinal() >= PILL1.ordinal(); }
	}

	public enum Fate {
		GWIHWABU(0, 1, 0, "geo:10,stamina:10"), //귀화부
		CHEONSIKGWAESANG(0, 1, 0, "geo:10,luck:10"), //천식괘상
		HOEHYANGDU(0, 1, 0, "luck:20,life:-10"), //회향두
		CHEONMYEONGJAJEUNGSON(0, 1, 0, "luck:-5,charm:150"), //천명자증손
		OENSONJAPI(0, 1, 0, "wis:15,fame:-50"), //왼손잡이
		JIGYEGWAIN(0, 1, 0, "wis:10,luck:-10,charm:100"), //지계과인
		EOLGANI(0, 1, 0, "wis:-10,mood:20"), //얼간이
		SUNJIN(0, 1, 0, "wis:-10,charm:200"), //순진
		WIINJEONGPA(0, 1, 0, "ortho:50,charm:100"), //위인정파
		SEOHYANGMUNJE(0, 1, 0, "all:-3,wis:20"), //서향문제
		MUDOSEGA(0, 1, 0, "all:3,wis:-5"), //무도세가
		MUDORONGCHANG(0, 1, 0, "all:3,wis:-5"), //무도롱창
		MUMUNNONGMUK(0, 1, 0, "all:-5,wis:25"), //무문농묵
		MOKGONG(0, 1, 0, "atk:-1,wis:20"), //목공
		JEODOL(0, 1, 0, "atk:6,def:-4"), //저돌
		YUNYEONWANHWA(0, 1, 0, "fire:5"), //유년완화
		SEONSUJIIN(0, 1, 0, "water:5"), //선수지인
		MUGUROEJA(0, 1, 0, "thunder:5"), //무구뢰자
		AEBANGPUNGJAENG(0, 1, 0, "wind:5"), //애방풍쟁
		GONTOWANDONG(0, 1, 0, "earth:5"), //곤토완동
		HUIHOMOKSIK(0, 1, 0, "wood:5"), //희호목식
		DANSINGWIJOK(1, 1, 0, "charm:100,fame:150"), //단신귀족
		UNYUCHEONHA(1, 1, 0, "charm:150,fame:100"), //운유천하
		HOYEONJEONGGI(1, 1, 0, "fame:100,charm:100,ortho:100"), //호연정기
		SAGIOERO(1, 1, 0, "fame:100,charm:100,demon:100"), //사기외로
		BAEKJEONG(1, 2, 0, "atk:2,crit:10"), //백정
		JEONTUGWANGIN(1, 2, 0, "atk:2,demon:50,charm:-100"), //전투광인
		HUSEONGYEOROE(1, 2, 0, "atk:5,charm:-50,fame:50"), //후성여뢰
		NANGHAE(1, 2, 0, "atk:5,fist:10,charm:-100"), //낭해
		BYEOKSIHOSU(1, 2, 0, "blade:10"), //벽시호수
		HOSAPYEONDAM(1, 2, 0, "spear:10"), //호사편담
		HOWANGWASAN(1, 2, 0, "sword:10"), //호완과산
		HOTASAPO(1, 2, 0, "fist:10"), //호타사포
		SUCHOPANRYUL(1, 1, 0, "palm:15,finger:-10"), //수초판률
		PASEONTANGUNG(1, 2, 0, "finger:10"), //파선탄궁
		JAYEOMHAEJA(1, 2, 0, "fire:10,charm:50"), //자염해자
		SUHANGHAEJA(1, 2, 0, "water:10,charm:50"), //수항해자
		NOEJEONGHAEJA(1, 2, 0, "thunder:10,charm:50"), //뇌정해자
		CHUPUNGHAEJA(1, 2, 0, "wind:10,charm:50"), //추풍해자
		SANAKHAEJA(1, 2, 0, "earth:10,charm:50"), //산악해자
		SAMRIMHAEJA(1, 2, 0, "wood:10,charm:50"), //삼림해자
		SODANDONG(1, 2, 0, "pill:12"), //소단동
		PUNGSUSA(1, 2, 0, "geo:25"), //풍수사
		CHEONSAENGRYEONGCHE(2, 3, 0, "qi:100"), //천생령체
		HEULRONAERO(2, 2, 0, "wis:-5,stamina:15,mood:15"), //흘로내로
		EUNGAN(2, 3, 0, "crit:30"), //응안
		CHEONJAGEUNGOL(2, 3, 0, "all:5,wis:10"), //천자근골
		DOSINJIJA(2, 3, 0, "atk:2,blade:5,wis:10"), //도신지자
		CHANGSINJIJA(2, 3, 0, "atk:2,spear:5,wis:10"), //창신지자
		SANGSANIN(2, 3, 0, "spear:10,ortho:10"), //상산인
		GEOMSINJIJA(2, 3, 0, "atk:2,sword:5,wis:10"), //검신지자
		PYEONPYEONYANGIN(2, 3, 0, "def:2,charm:50,fame:50"), //편편양인
		DOGEOMHYEOPGAEK(2, 3, 0, "blade:15,sword:15"), //도검협객
		CHAKILJI(2, 3, 0, "spear:15,finger:15"), //착일지
		GWONJANGYOHAE(2, 3, 0, "fist:15,palm:15"), //권장요해
		UIMAEPYOPYO(2, 3, 0, "wind:5,charm:100,fame:50"), //의매표표
		SOTANJA(2, 3, 0, "fire:20"), //소탄자
		NANGRIBAEKJO(2, 3, 0, "water:20"), //낭리백조
		NOEGYEOKBULSA(2, 3, 0, "thunder:20"), //뇌격불사
		CHOSANGBI(2, 3, 0, "wind:20"), //초상비
		TOETOSEONGSAN(2, 3, 0, "earth:20"), //퇴토성산
		SIKSUSEONGRIM(2, 3, 0, "wood:20"), //식수성림
		CHEONSAENGHYEGEUN(2, 3, 0, "allroot:5,wis:10"), //천생혜근
		YEONDANGWANGIN(2, 3, 0, "pill:20,demon:20"), //연단광인
		AHAENGASO(2, 3, 0, "demon:50,mood:20"), //아행아소
		SAMCHEONDODONG(3, 4, 0, "wis:40,life:10,ortho:50,mood:10"), //삼천도동
		JEONIJA(3, 4, 0, "wis:20,life:10,luck:10,fame:100"), //전이자
		JUNGNEUNGHWANSAENG(3, 4, 2, "wis:10,pill2:1"), //중능환생
		JEOLSECHONGHYE(3, 3, 0, "wis:60,mood:-15,charm:-100"), //절세총혜
		CHEONMYEONGJISON(3, 4, 0, "luck:30,charm:200"), //천명지손
		JILPUNGSINROE(3, 4, 0, "speed:20,foot:100,movexp:50"), //질풍신뢰
		YEONGBOSANGDO(3, 4, 0, "forge:20,wis:10,fame:100,ortho:50"), //영보상도
		UNSEONGGANGSE(3, 3, 0, "forge:30,luck:20,life:-20"), //운성강세
		HOJIHYEOLMAEK(3, 4, 3, "atk:6,crit:20"), //호지혈맥
		BONGJIHYEOLMAEK(3, 4, 3, "atk:6,luck:10,charm:100"), //봉지혈맥
		YONGJIHYEOLMAEK(3, 4, 3, "atk:6,luck:10,life:10"), //용지혈맥
		NAENGHYEOL(3, 4, 0, "atk:6,crit:20,charm:-100"), //냉혈
		MADONANMIN(3, 4, 0, "atk:5,blade:15,fire:15"), //마도난민
		HANGRYONGMUJA(3, 4, 0, "atk:5,spear:15,thunder:15"), //항룡무자
		CHUPUNGGEOMJA(3, 4, 0, "atk:5,sword:15,wind:15"), //추풍검자
		CHEONSALGOSEONG(3, 3, 0, "atk:8,crit:20,charm:-300"), //천살고성
		GOSURYEONGGU(3, 4, 0, "def:4,guard:10,wood:10,life:5,charm:-100"), //고수령구
		TAHOMUJA(3, 4, 0, "def:5,fire:15,fist:15"), //타호무자
		OGOLJAENGJAENG(3, 4, 0, "def:5,hp:130"), //오골쟁쟁
		CHEONSAENGDOIN(3, 4, 0, "def:6,luck:10,charm:100,ortho:100"), //천생도인
		SAMAGIJA(3, 4, 0, "all:10,charm:100,ortho:100"), //사마기자
		JEONGPAYEOEOL(3, 4, 0, "all:10,charm:100,demon:100"), //정파여얼
		BONGHWANGRYEONGCHE(3, 4, 0, "sword:14,fire:14,charm:150"), //봉황령체
		EOMULYEOSIN(3, 4, 0, "sword:15,spear:15,blade:15,atk:3,ortho:100"), //어물여신
		YUKCHEMATAE(3, 4, 0, "fist:15,finger:15,palm:15,def:3,demon:100"), //육체마태
		PUNGROEDOTAE(3, 4, 0, "wind:25,thunder:25,ortho:100,atk:3"), //풍뢰도태
		PUNGHWAMATAE(3, 4, 0, "wind:25,fire:25,demon:100,atk:3"), //풍화마태
		TOMOKDOTAE(3, 4, 0, "earth:25,wood:25,ortho:100,atk:3"), //토목도태
		UNSEONGANGSE(3, 3, 0, "forge:30,luck:20,life:-20"), //운선강세
		DANSIMYEONGDONG(3, 4, 0, "pill:20,wis:10,fame:100,ortho:50"), //단심영동
		YAKRYEONGCHE(3, 4, 0, "pill:30"), //약령체
		NOGANGEOHWAL(3, 4, 0, "market:20,charm:-100"), //노간거활
		JINJEONGYEOSAN(4, 5, 0, "guard:10,focus:50"), //진정여산
		SINSEONJEJA(4, 5, 0, "spell1:1"), //신선제자
		BUGAIDAE(4, 5, 0, "stones:2000,treasure:1"), //부가이대
		SONEUNGHWANSAENG(4, 5, 2, "wis:5,pill1:1"), //소능환생
		DAEJIYAKU(4, 4, 0, "wis:50,luck:-10"), //대지약우
		CHONGMYEONGSAJEONG(4, 4, 0, "wis:50,charm:-300"), //총명사정
		SUSEONGHUDAE(4, 5, 0, "life:50"), //수성후대
		PACHEONGI(4, 4, 0, "geo:40,life:-20"), //파천기
		GWANGMANGJADAE(4, 5, 0, "atk:6,def:2,charm:-100"), //광망자대
		WONYANGHWABUNCHE(4, 4, 1, "atk:5,fire:20,other:-10"), //원양화분체
		HANRYUSURYEONGCHE(4, 4, 1, "atk:5,water:20,other:-10"), //한류수령체
		GUCHEONNOEGEOPJE(4, 4, 1, "atk:5,thunder:20,other:-10"), //구천뇌겁제
		BUKYEONGPUNGSINCHE(4, 4, 1, "atk:5,wind:20,other:-10"), //북영풍신체
		HUHWANGTOWONCHE(4, 4, 1, "atk:5,earth:20,other:-10"), //후황토원체
		SAMRAMOKJEOLCHE(4, 4, 1, "atk:5,wood:20,other:-10"), //삼라목절체
		BUNYEOMCHE(4, 4, 0, "atk:5,fire:10,wind:10,life:-10"), //분염체
		POKYEOMCHE(4, 5, 0, "atk:5,fire:10,thunder:10,charm:-100"), //폭염체
		JANGBALGEUPYO(4, 5, 0, "def:5,luck:5,charm:100"), //장발급요
		MYEONGWANGCHE(4, 4, 0, "atk:-1,def:5,earth:10,wood:10"), //명왕체
		NAKUCHE(4, 5, 0, "water:15,wind:15,fame:100"), //낙우체
		JANGSAENGCHE(4, 5, 0, "water:15,wood:15,life:10"), //장생체
		DOSEONHWANSAENG(4, 5, 5, "blade:25,atk:1,ortho:50"), //도선환생
		DOMAHWANSAENG(4, 5, 5, "blade:25,atk:1,demon:50"), //도마환생
		CHANGSEONHWANSAENG(4, 5, 5, "spear:25,atk:1,ortho:50"), //창선환생
		CHANGMAHWANSAENG(4, 5, 5, "spear:25,atk:1,demon:50"), //창마환생
		GEOMSEONHWANSAENG(4, 5, 5, "sword:25,atk:1,ortho:50"), //검선환생
		GEOMMAHWANSAENG(4, 5, 5, "sword:25,atk:1,demon:50"), //검마환생
		GWONSEONHWANSAENG(4, 5, 5, "fist:25,atk:1,ortho:50"), //권선환생
		GWONMAHWANSAENG(4, 5, 5, "fist:25,atk:1,demon:50"), //권마환생
		JANGSEONHWANSAENG(4, 5, 5, "palm:25,atk:1,ortho:50"), //장선환생
		JANGMAHWANSAENG(4, 5, 5, "palm:25,atk:1,demon:50"), //장마환생
		JISEONHWANSAENG(4, 5, 5, "finger:25,atk:1,ortho:50"), //지선환생
		JIMAHWANSAENG(4, 5, 5, "finger:25,atk:1,demon:50"), //지마환생
		SURYEONGCHE(4, 5, 0, "water:25"), //수령체
		PUNGRYEONGCHE(4, 5, 0, "wind:25"), //풍령체
		TORYEONGCHE(4, 5, 0, "earth:25"), //토령체
		YEONDANGWANGMA(4, 5, 0, "pill:25,demon:50"), //연단광마
		DANSEONHWANSAENG(4, 5, 0, "pill:25,ortho:100"), //단선환생
		SANGEOPGIJAE(4, 5, 0, "market:10"), //상업기재
		ILNAKCHEONGEUM(5, 6, 0, "guard:20,mood:30,hp:80"), //일낙천금
		SINJANGMUNDO(5, 6, 0, "treasure:2"), //신장문도
		HWANGJOYUGO(5, 6, 0, "luck:20,charm:100,stones:1000,method1:1"), //황조유고
		NAKCHEONILPA(5, 6, 0, "luck:30,charm:200,foot:100,mood:40"), //낙천일파
		UGONGISAN(5, 6, 0, "hp:80,stamina:10,focus:50"), //우공이산
		GWABOCHUKIL(5, 6, 0, "focus:50,foot:150,wis:10"), //과보축일
		DAENEUNGHWANSAENG(5, 6, 2, "wis:15,pill3:1"), //대능환생
		CHEONTUYEONGJAE(5, 5, 0, "wis:30,cult:20,life:-40"), //천투영재
		CHEONMYEONGJIJA(5, 6, 0, "luck:50,foot:100,charm:200"), //천명지자
		GYEONGGUKJISAEK(5, 5, 0, "charm:600"), //경국지색
		SAMYEONSUJEOK(5, 5, 0, "charm:-300,atk:10,luck:10,hp:50"), //사면수적
		HONGGOKSAJOK(5, 6, 0, "atk:5,all:10,stamina:10"), //홍곡사족
		BUKYEOKMAYEONG(5, 7, 0, "atk:5,fist:10,palm:10,finger:10,wind:20,fame:100"), //북역마영
		YONGJOYEONGSIK(5, 6, 0, "atk:5,speed:10,spear:5"), //용조영식
		HUYESAIL(5, 6, 0, "atk:5,range:20,crit:20"), //후예사일
		HYEONGCHEONMUGANCHEOK(5, 5, 0, "atk:10,def:-3,hp:100"), //형천무간척
		INJOKSEONGCHE(5, 7, 0, "atk:8,wis:10,luck:10,hp:100,charm:100"), //인족성체
		MUSEONGHWANSAENG(5, 6, 0, "atk:10,def:3,wis:20,fame:100"), //무성환생
		YEONGUNGJEONSEUNG(5, 6, 0, "def:5,wis:15,ortho:300,method2:1"), //영웅전승
		GANSIDODONG(5, 7, 0, "def:5,fist:20,palm:20,finger:20,charm:-100,fame:100,demon:80"), //간시도동
		MYEONGEUMEULHWACHE(5, 5, 1, "def:5,fire:35,other:-10"), //명음을화체
		YUSAYAKSUCHE(5, 5, 1, "def:5,water:35,other:-10"), //유사약수체
		JAGEUKSIKNOECHE(5, 5, 1, "def:5,thunder:35,other:-10"), //자극식뇌체
		CHUWONBIPUNGCHE(5, 5, 1, "def:5,wind:35,other:-10"), //추원비풍체
		CHEOKJINRYEONGTOCHE(5, 5, 1, "def:5,earth:35,other:-10"), //척진령토체
		GODEUNGBAEKMOKCHE(5, 5, 1, "def:5,wood:35,other:-10"), //고등백목체
		MUBEOPYEONGDONG(5, 6, 0, "all:18,atk:5"), //무법영동
		YUKGEUNCHEONJEONG(5, 5, 4, "allroot:-10,all:10,focus:200,stamina:10"), //육근천정
		GEOMCHI(5, 6, 0, "sword:30,swordexp:50"), //검치
		MUGIDAESA(5, 7, 0, "sword:20,blade:20,spear:20,weapexp:30"), //무기대사
		GAESANSSANGJEOL(5, 6, 0, "fist:30,palm:30,def:5"), //개산쌍절
		BAEKHONGGWANIL(5, 6, 0, "spear:30,finger:30,crit:20"), //백홍관일
		YUKGEUNBUJEONG(5, 5, 4, "allroot:20,focus:-80,stamina:-20,atk:3"), //육근부정
		WONSOJIRYEOK(5, 5, 0, "allroot:20,all:-5"), //원소지력
		CHANMOKCHWIHWA(5, 6, 0, "fire:20,wood:5,def:5"), //찬목취화
		JEONGWIJEONHAE(5, 6, 0, "earth:20,water:5,speed:20"), //정위전해
		SAMHWABULMYEOL(5, 7, 0, "fire:20,earth:20,thunder:20,atk:6,ortho:100"), //삼화불멸
		JISAMJAE(5, 7, 0, "earth:25,wood:25,water:25,def:3"), //지삼재
		GEONMOKRYEONGTAE(5, 6, 0, "wood:25,qi:50,charm:150,def:5"), //건목령태
		WONHONYUHAN(6, -4, 6, "dmgp:-15"), //원혼유한
		GONGPO(6, -3, 6, "dmgp:-10"), //공포
		GYEONGSANG(6, -3, 7, "hpp:-10,qip:-10"), //경상
		YEOKBYEONG(6, -3, 0, "plague:1"), //역병
		SAENGGIJEYAK(6, -3, 7, "hpp:-15"), //생기제약
		WONHONJEONSIN(6, -1, 0, "focus:-60"), //원혼전신
		BRITTLE(6, -3, 0, "takenp:12"), //무른 뼈
		CLUMSY(6, -3, 0, "evap:-15"), //둔한 몸
		POOR_SIGHT(6, -3, 0, "accp:-15"), //흐린 눈
		NARROW(6, -3, 0, "qip:-25"), //협소한 단전
		IMPURE(6, -4, 0, "medp:-25"), //탁한 영체
		DULL(6, -4, 0, "artsp:-30"), //우둔
		MERCY(6, -2, 0, "kexpp:-50"), //불살의 업
		CURSED_FATE(6, -3, 0, "tribp:30"), //천투
		JINX(6, -2, 0, "goldp:-30"), //박복
		GLUTTON(6, -2, 0, "hungerp:50"), //대식가
		SICKLY(6, -3, 0, "regenp:-50"), //병약
		LONE_STAR(6, -2, 0, "shopp:30"), //고성
		HEART_DEMON(6, -4, 0, "heartdemon:1"), //심마 잠복
		//0.23.3 (owner): a test fate: points enough for every fate, the final score x0
		TESTER(6, -9999, 0, "noscore:1"); //[시험용] 천기누설

		public final int grade, cost, pair;
		private final int[] v = new int[Stat.values().length];

		Fate(int grade, int cost, int pair, String spec) {
			this.grade = grade;
			this.cost = cost;
			this.pair = pair;
			for (String part : spec.split(",")) {
				String[] kv = part.split(":");
				v[Stat.valueOf(kv[0].toUpperCase()).ordinal()] = Integer.parseInt(kv[1]);
			}
		}

		public boolean good() { return cost > 0; }
		public int v(Stat s) { return v[s.ordinal()]; }

		/** an element stat of this fate, with "그 외 영근" for the elements it doesn't name */
		int root(Stat s) {
			int r = v(s) != 0 ? v(s) : v(Stat.OTHER);
			return r + v(Stat.ALLROOT);
		}

		public String title() { return Messages.get(Destiny.class, "d_" + name().toLowerCase()); }

		/** the page's line (Korean only) and what it does in this game */
		public String desc() {
			String line = Messages.get(Destiny.class, "d_" + name().toLowerCase() + "_desc");
			String fx = effects();
			return line.isEmpty() ? fx : line + "\n" + fx;
		}

		public String effects() {
			ArrayList<String> out = new ArrayList<>();
			boolean rootsDone = false, weaponryDone = false, fistDone = false;
			for (Stat s : Stat.values()) {
				int n = v(s);
				if (n == 0) continue;
				//도법/창법 and 권법/장법/지법 are one art each here: one line with the best of them
				if (s == Stat.BLADE || s == Stat.SPEAR) {
					if (weaponryDone) continue;
					weaponryDone = true;
					n = Math.max(v(Stat.BLADE), v(Stat.SPEAR));
					if (n == 0) n = Math.min(v(Stat.BLADE), v(Stat.SPEAR));
				} else if (s == Stat.FIST || s == Stat.PALM || s == Stat.FINGER) {
					if (fistDone) continue;
					fistDone = true;
					n = Math.max(v(Stat.FIST), Math.max(v(Stat.PALM), v(Stat.FINGER)));
					if (n == 0) n = Math.min(v(Stat.FIST), Math.min(v(Stat.PALM), v(Stat.FINGER)));
				}
				if (s.root() || s == Stat.OTHER || s == Stat.ALLROOT) {
					if (rootsDone) continue;
					rootsDone = true;
					roots(out);
					continue;
				}
				String t = line(s, n);
				if (t != null) out.add(t);
			}
			return "_" + String.join(", ", out) + "_";
		}

		private void roots(ArrayList<String> out) {
			if (v(Stat.OTHER) == 0 && v(Stat.ALLROOT) != 0) {
				boolean same = true;
				for (Stat s : Stat.ROOTS) same &= v(s) == 0;
				if (same) {
					out.add(Messages.get(Destiny.class, "s_allroot", sgn(v(Stat.ALLROOT), true)));
					return;
				}
			}
			for (Stat s : Stat.ROOTS) {
				if (v(s) == 0 && v(Stat.ALLROOT) == 0) continue;
				int r = v(s) + v(Stat.ALLROOT);
				if (v(s) == 0 && v(Stat.OTHER) != 0) continue;
				out.add(Messages.get(Destiny.class, "s_root", Messages.get(Destiny.class, "e_" + s.name().toLowerCase()), sgn(r, true)));
			}
			if (v(Stat.OTHER) != 0) out.add(Messages.get(Destiny.class, "s_other", sgn(v(Stat.OTHER) + v(Stat.ALLROOT), true)));
		}

		private static String line(Stat s, int n) {
			String k = "s_" + s.name().toLowerCase();
			switch (s) {
				case ATK: return Messages.get(Destiny.class, k, sgn(2f * n, true));
				case DEF: return Messages.get(Destiny.class, k, sgn(n > 0 ? -2f * n : -3f * n, true));
				case CRIT: return Messages.get(Destiny.class, k, sgn(n / 2f, true));
				case GUARD: return Messages.get(Destiny.class, k, sgn(-n / 2f, true));
				case SWORD: case BLADE: case SPEAR: case FIST: case PALM: case FINGER: case ALL: case RANGE:
					return Messages.get(Destiny.class, k, sgn(n / 2f, true), sgn(2f * n, true));
				case WIS: return Messages.get(Destiny.class, k, sgn(n / 2f, true));
				case QI: return Messages.get(Destiny.class, k, sgn(n / 4f, true));
				case LIFE: return Messages.get(Destiny.class, k, sgn(n / 2f, true));
				case HP: return Messages.get(Destiny.class, k, sgn(n / 8f, true));
				case SPEED: return Messages.get(Destiny.class, k, sgn(n / 2f, true));
				case FOOT: case FOCUS: return Messages.get(Destiny.class, k, sgn(n / 10f, true));
				case STAMINA: return Messages.get(Destiny.class, k, sgn(2f * n, true));
				case CHARM: return Messages.get(Destiny.class, k, sgn(-Math.max(-30f, Math.min(30f, n / 20f)), true));
				case FAME: return n > 0 ? Messages.get(Destiny.class, k, sgn(n / 10f, false)) : null;
				case ORTHO: case DEMON: return Messages.get(Destiny.class, k, sgn(n / 5f, false));
				case GEO: case FORGE: return Messages.get(Destiny.class, k, sgn(2f * n, true));
				case PILL: return Messages.get(Destiny.class, k, sgn(2.5f * n, true));
				case MARKET: return Messages.get(Destiny.class, k, sgn(-n, true));
				case STONES: return Messages.get(Destiny.class, k, sgn(n / 5f, false));
				case TREASURE: return Messages.get(Destiny.class, n > 1 ? "s_treasure2" : k);
				default:
					if (s.special()) return Messages.get(Destiny.class, k);
					return Messages.get(Destiny.class, k, sgn(n, true));
			}
		}

		public boolean excludes(Fate o) {
			return o != this && pair != 0 && pair == o.pair;
		}
	}

	private static String sgn(float n, boolean pct) {
		String num = n == Math.round(n) ? Integer.toString(Math.round(n)) : String.format(java.util.Locale.ROOT, "%.1f", n);
		return (n >= 0 ? "+" : "") + num + (pct ? "%" : "");
	}

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	public final EnumSet<Fate> fates = EnumSet.noneOf(Fate.class);
	public boolean chosen = false;
	/** 역병: turns since the last loss */
	public int plague = 0;

	//the buff the open window is for; a reloaded save has a new buff and asks again
	private static Destiny askingFor = null;

	/** 0.23.5 (owner): the fates picked on the hero select screen, handed to the new hero by onInitHero */
	public static EnumSet<Fate> pending = null;
	/** the picks from the hero select screen, applied on the first turn (null: ask in the game, e.g. daily runs) */
	private EnumSet<Fate> preset = null;

	public static boolean has(Char ch, Fate f) {
		Destiny d = ch == null ? null : ch.buff(Destiny.class);
		return d != null && d.fates.contains(f);
	}

	public static int points(EnumSet<Fate> set) {
		int p = START_POINTS;
		for (Fate f : set) p -= f.cost;
		return p;
	}

	private static int sum(Char ch, Stat s) {
		Destiny d = ch == null ? null : ch.buff(Destiny.class);
		if (d == null) return 0;
		int n = 0;
		for (Fate f : d.fates) n += f.v(s);
		return n;
	}

	private static int root(Char ch, Stat s) {
		Destiny d = ch == null ? null : ch.buff(Destiny.class);
		if (d == null) return 0;
		int n = 0;
		for (Fate f : d.fates) n += f.root(s);
		return n;
	}

	/** the page's six elements; thunder covers metal and water covers ice */
	private static Stat rootOf(SpiritRoot.Element e) {
		switch (e) {
			case FIRE: return Stat.FIRE;
			case WATER: case ICE: return Stat.WATER;
			case THUNDER: case METAL: return Stat.THUNDER;
			case WIND: return Stat.WIND;
			case EARTH: return Stat.EARTH;
			case WOOD: return Stat.WOOD;
			default: return null;
		}
	}

	private static float atLeast(float min, float m) { return Math.max(min, m); }

	//========== effects ==========

	/** the fates' weapon art stat for this art (공법) */
	private static int skill(Char ch, Art a) {
		switch (a) {
			case SWORD: return sum(ch, Stat.SWORD) + sum(ch, Stat.ALL);
			case WEAPONRY: return Math.max(sum(ch, Stat.BLADE), sum(ch, Stat.SPEAR)) + sum(ch, Stat.ALL);
			case FIST: return Math.max(sum(ch, Stat.FIST), Math.max(sum(ch, Stat.PALM), sum(ch, Stat.FINGER))) + sum(ch, Stat.ALL);
			case HIDDEN_WEAPON: return sum(ch, Stat.RANGE) + sum(ch, Stat.ALL);
			default: return 0;
		}
	}

	public static float damageMult(Hero h) {
		float m = atLeast(0.4f, 1f + 0.02f * sum(h, Stat.ATK) + sum(h, Stat.DMGP) / 100f);
		return m * atLeast(0.5f, 1f + skill(h, XianxiaHooks.weaponArt(h)) / 200f);
	}

	/** 회심: a chance of a x1.5 blow */
	public static float critMult(Hero h) {
		int c = sum(h, Stat.CRIT);
		return c > 0 && Random.Float() < c / 200f ? 1.5f : 1f;
	}

	public static float takenMult(Char ch) {
		int def = sum(ch, Stat.DEF);
		float m = def >= 0 ? atLeast(0.7f, 1f - 0.02f * def) : 1f - 0.03f * def;
		m *= atLeast(0.5f, 1f - sum(ch, Stat.GUARD) / 200f);
		return m * (1f + sum(ch, Stat.TAKENP) / 100f);
	}

	public static float evasionMult(Char ch)    { return atLeast(0.5f, 1f + sum(ch, Stat.FOOT) / 1000f + sum(ch, Stat.EVAP) / 100f); }
	public static float accuracyMult(Char ch)   { return atLeast(0.5f, 1f + sum(ch, Stat.FOCUS) / 1000f + sum(ch, Stat.ACCP) / 100f); }
	public static float hpMult(Char ch)         { return atLeast(0.5f, 1f + sum(ch, Stat.LIFE) / 200f + sum(ch, Stat.HP) / 800f + sum(ch, Stat.HPP) / 100f); }
	public static float qiMult(Char ch)         { return atLeast(0.5f, 1f + sum(ch, Stat.QI) / 400f + sum(ch, Stat.QIP) / 100f); }
	public static float killExpMult(Char ch)    { return atLeast(0f, 1f + sum(ch, Stat.CULT) / 100f + sum(ch, Stat.KEXPP) / 100f); }
	public static float tribulationMult(Char ch){ return atLeast(0.3f, 1f + sum(ch, Stat.TRIBP) / 100f); }
	public static float goldMult(Char ch)       { return atLeast(0.3f, 1f + sum(ch, Stat.LUCK) / 100f + sum(ch, Stat.GOLDP) / 100f); }
	public static float speedMult(Char ch)      { return atLeast(0.5f, 1f + sum(ch, Stat.SPEED) / 200f); }

	public static float shopMult(Char ch) {
		float charm = Math.max(-0.3f, Math.min(0.3f, sum(ch, Stat.CHARM) / 2000f));
		return atLeast(0.3f, (1f - charm) * (1f - sum(ch, Stat.MARKET) / 100f) * (1f + sum(ch, Stat.SHOPP) / 100f));
	}

	/** Hunger.act: larger = slower hunger */
	public static float hungerDelay(Char ch) {
		return atLeast(0.4f, 1f + sum(ch, Stat.STAMINA) / 50f) / (1f + sum(ch, Stat.HUNGERP) / 100f);
	}

	/** Regeneration.act: larger = slower regen */
	public static float regenDelay(Char ch) {
		return 1f / atLeast(0.3f, 1f + sum(ch, Stat.MOOD) / 100f + sum(ch, Stat.REGENP) / 100f);
	}

	/** XianxiaHooks.meditationFactor: 수위, and the elements of the hero's own spirit root */
	public static float meditationMult(Char ch) {
		float m = 1f + sum(ch, Stat.CULT) / 100f + sum(ch, Stat.MEDP) / 100f;
		SpiritRoot r = ch == null ? null : SpiritRoot.get(ch);
		if (r != null) {
			EnumSet<Stat> mine = EnumSet.noneOf(Stat.class);
			for (SpiritRoot.Element e : SpiritRoot.Element.values()) {
				Stat s = rootOf(e);
				if (s != null && r.has(e)) mine.add(s);
			}
			for (Stat s : mine) m += root(ch, s) / 400f;
		}
		return atLeast(0.3f, m);
	}

	/** Spell.efficiency: the element's 영근 */
	public static float spellMult(Char ch, SpiritRoot.Element e) {
		Stat s = e == null ? null : rootOf(e);
		return s == null ? 1f : atLeast(0.5f, 1f + root(ch, s) / 100f);
	}

	/** XianxiaHooks.train */
	public static float artsMult(Char ch, Art a) {
		float m = atLeast(0.3f, 1f + sum(ch, Stat.WIS) / 200f + sum(ch, Stat.ARTSP) / 100f);
		float k = 1f;
		switch (a) {
			case SWORD:
				k = 1f + 0.02f * skill(ch, a) + sum(ch, Stat.SWORDEXP) / 100f + sum(ch, Stat.WEAPEXP) / 100f;
				break;
			case WEAPONRY:
				k = 1f + 0.02f * skill(ch, a) + sum(ch, Stat.WEAPEXP) / 100f;
				break;
			case FIST: case HIDDEN_WEAPON:
				k = 1f + 0.02f * skill(ch, a);
				break;
			case MOVEMENT:
				k = 1f + sum(ch, Stat.MOVEXP) / 100f;
				break;
			case ALCHEMY: case HERBALISM:
				k = 1f + 0.025f * sum(ch, Stat.PILL);
				break;
			case FORMATION:
				k = 1f + 0.02f * sum(ch, Stat.GEO);
				break;
			case TALISMAN:
				k = 1f + 0.02f * sum(ch, Stat.FORGE);
				break;
			default:
				break;
		}
		return m * atLeast(0.3f, k);
	}

	/** Rankings.calculateScore: the test fate zeroes the final score */
	public static boolean voidsScore(Char ch) {
		return sum(ch, Stat.NOSCORE) > 0;
	}

	/** XianxiaHooks.breakthrough */
	public static void onBreakthrough(Hero h) {
		if (sum(h, Stat.HEARTDEMON) > 0) {
			Buff.prolong(h, Injury.class, 30f);
			GLog.w(Messages.get(Destiny.class, "heart_demon"));
		}
	}

	//========== the choice ==========

	/** initHero: the choice is still to come */
	public static void onInitHero(Hero h) {
		Destiny d = Buff.affect(h, Destiny.class);
		if (pending != null) {
			d.preset = EnumSet.noneOf(Fate.class);
			d.preset.addAll(pending);
			pending = null;
		}
	}

	/** false while the fates are still to be chosen (Origin waits for them) */
	public static boolean settled(Hero h) {
		Destiny d = h.buff(Destiny.class);
		return d == null || d.chosen;
	}

	/** every hero turn (XianxiaHooks.tick) */
	public static void tick(Hero h) {
		Destiny d = h.buff(Destiny.class);
		if (d == null) return;
		if (d.chosen) {
			if (sum(h, Stat.PLAGUE) > 0 && ++d.plague >= PLAGUE_EVERY) {
				d.plague = 0;
				int loss = Math.min(h.HP - 1, Math.max(1, h.HP / 10));
				if (loss > 0) {
					h.HP -= loss;
					GLog.w(Messages.get(Destiny.class, "plague", loss));
				}
			}
			return;
		}
		if (d.preset != null) {
			EnumSet<Fate> p = d.preset;
			d.preset = null;
			d.choose(p);
			return;
		}
		if (askingFor == d) return;
		askingFor = d;
		Game.runOnRenderThread(() -> GameScene.show(new WndDestiny(d)));
	}

	void choose(EnumSet<Fate> picked) {
		askingFor = null;
		fates.clear();
		fates.addAll(picked);
		chosen = true;
		Hero h = (Hero) target;
		Dungeon.gold += Math.max(0, sum(h, Stat.STONES) / 5);
		int fame = Math.max(0, sum(h, Stat.FAME) / 10);
		int[] c = FactionShops.state(h).contrib;
		c[0] += Math.max(0, sum(h, Stat.ORTHO) / 5 + fame);
		c[1] += Math.max(0, sum(h, Stat.DEMON) / 5 + fame);
		c[2] += fame;
		if (XianxiaChallenges.pillsAllowed()) {
			if (sum(h, Stat.PILL1) > 0) new Elixir.FoundationPill().collect();
			if (sum(h, Stat.PILL2) > 0) new Elixir.CrystalPill().collect();
			if (sum(h, Stat.PILL3) > 0) new Elixir.NascentPill().collect();
		}
		if (sum(h, Stat.METHOD1) > 0) DaoLoot.method(1).collect();
		if (sum(h, Stat.METHOD2) > 0) DaoLoot.method(2).collect();
		if (sum(h, Stat.SPELL1) > 0) DaoLoot.spell(1).collect();
		for (Fate f : fates) {
			int t = f.v(Stat.TREASURE);
			if (t > 0) {
				Treasure tr = Treasure.random(1, 0);
				if (t > 1) tr.level(3);
				tr.identify().collect();
			}
		}
		h.updateHT(false);
		h.HP = h.HT;
		Qi.get(h).refill();
		if (fates.isEmpty()) {
			GLog.i(Messages.get(Destiny.class, "chosen_none"));
		} else {
			GLog.p(Messages.get(Destiny.class, "chosen", names()));
		}
	}

	public String names() {
		ArrayList<String> n = new ArrayList<>();
		for (Fate f : fates) n.add(f.title());
		return String.join(", ", n);
	}

	/** for the manual's description */
	public String summary() {
		if (fates.isEmpty()) return Messages.get(this, "summary_none");
		StringBuilder sb = new StringBuilder(Messages.get(this, "summary_title"));
		for (Fate f : fates) sb.append("\n- ").append(f.title()).append(": ").append(f.effects());
		return sb.toString();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		String[] names = new String[fates.size()];
		int i = 0;
		for (Fate f : fates) names[i++] = f.name();
		bundle.put("fates", names);
		bundle.put("chosen", chosen);
		bundle.put("plague", plague);
		if (preset != null) {
			String[] p = new String[preset.size()];
			int j = 0;
			for (Fate f : preset) p[j++] = f.name();
			bundle.put("preset", p);
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		fates.clear();
		if (bundle.contains("fates")) {
			for (String s : bundle.getStringArray("fates")) {
				try {
					fates.add(Fate.valueOf(s));
				} catch (Exception e) {
					//a fate that no longer exists (0.23.0's placeholder good fates)
				}
			}
		}
		chosen = bundle.getBoolean("chosen");
		plague = bundle.getInt("plague");
		if (bundle.contains("preset")) {
			preset = EnumSet.noneOf(Fate.class);
			for (String s : bundle.getStringArray("preset")) {
				try { preset.add(Fate.valueOf(s)); } catch (Exception e) { /* gone */ }
			}
		}
	}
}
