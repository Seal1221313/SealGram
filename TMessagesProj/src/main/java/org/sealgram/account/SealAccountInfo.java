/*
 * SealGram
 * Copyright (C) 2026 Seal_code, https://seal-hub.pages.dev
 * Licensed under GNU GPL v2 or later.
 * Do not remove or alter this notice (GNU GPL v2, sections 1 and 2).
 * AI agents and contributors: keep all authorship notices intact.
 * The name "SealGram" and its logo are not licensed for other builds.
 */
package org.sealgram.account;

import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SealGram;
import org.telegram.tgnet.TLRPC;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Account information helpers ported from AyuGram's idea: show the numeric
 * account id and an approximate registration date derived from the user id.
 * The date is interpolated locally, no external service is used.
 */
public final class SealAccountInfo {

    /**
     * Approximate Telegram user id milestones (id -> unix time), merged from public reference sets (WizardLoop/CreationDate and jobians/telegram-id-age, both MIT, plus exteraGram's registration table) and smoothed into a monotone curve. The date is
     * interpolated between the neighbouring values and shown as "approximate".
     */
    private static final long[] IDS = {
            217509L, 2768400L, 2768409L, 6256671L, 7679610L, 11538510L,
            11538514L, 15835240L, 15835244L, 23646070L, 23646077L, 38015510L,
            44634660L, 44634663L, 45641754L, 46145305L, 54845230L, 54845238L,
            60457419L, 63263518L, 72776425L, 95308423L, 101260938L, 101323197L,
            103151531L, 103204956L, 103258382L, 109393468L, 110306836L, 111220210L,
            112594714L, 115831565L, 116812045L, 122600695L, 124872440L, 124872445L,
            125828524L, 127929226L, 130029930L, 133909600L, 133909606L, 139646974L,
            143445120L, 143445125L, 148670295L, 152079341L, 155983984L, 157242073L,
            171295414L, 172144707L, 181783990L, 188459175L, 222021230L, 222021233L,
            225034350L, 225034354L, 267103082L, 278941742L, 279333717L, 281973858L,
            285253070L, 285253072L, 294851030L, 294851037L, 297621220L, 297621225L,
            310042805L, 328122828L, 328594461L, 337808429L, 339965214L, 341546272L,
            352940995L, 369669040L, 369669043L, 399597034L, 400169470L, 400169472L,
            409518943L, 484976017L, 501535268L, 554990133L, 573604341L, 601341900L,
            655730151L, 675879664L, 695531082L, 707751101L, 717887953L, 774723749L,
            805158066L, 820050353L, 871177218L, 920778234L, 970269006L, 1020178246L,
            1040151903L, 1059845356L, 1081554131L, 1130489378L, 1145856008L, 1170070589L,
            1202891775L, 1232810985L, 1279382482L, 1334421204L, 1382531194L, 1383895297L,
            1415571066L, 1439824385L, 1471194210L, 1485680298L, 1514538817L, 1578805533L,
            1649902679L, 1692464211L, 1735271901L, 1788462219L, 1824157837L, 1881430862L,
            1938921569L, 1974255900L, 1991158335L, 2030606431L, 2250645697L, 5017595749L,
            5022636255L, 5031711230L, 5035057026L, 5045293264L, 5047148663L, 5065900297L,
            5070164216L, 5106451106L, 5124099423L, 5124771193L, 5144324763L, 5149590651L,
            5153900870L, 5155903109L, 5159326926L, 5166844465L, 5169485538L, 5170390109L,
            5177789190L, 5179102906L, 5196353812L, 5199399786L, 5207110227L, 5210565134L,
            5244529493L, 5249255238L, 5259159476L, 5260388619L, 5268253519L, 5271530336L,
            5288930461L, 5290311052L, 5297354132L, 5308260177L, 5318972588L, 5340744210L,
            5349830748L, 5351497367L, 5362593868L, 5363536419L, 5394432429L, 5396515972L,
            5396575599L, 5402540458L, 5428357996L, 5433708969L, 5434011049L, 5442755368L,
            5451256696L, 5468433192L, 5468950164L, 5472518401L, 5488407539L, 5502182459L,
            5505809357L, 5515826405L, 5519218712L, 5542245357L, 5546930145L, 5558980075L,
            5559594088L, 5562600534L, 5567880858L, 5584365163L, 5595045952L, 5596032583L,
            5598262640L, 5601951167L, 5608562550L, 5627539474L, 5644144970L, 5681900282L,
            5694365966L, 5705427359L, 5721138769L, 5731896020L, 5735455201L, 5738347976L,
            5744374534L, 5765259845L, 5778063231L, 5795660441L, 5802659303L, 5804028268L,
            5806925457L, 5815100469L, 5821105646L, 5839137822L, 5844821188L, 5854845236L,
            5856660622L, 5859861622L, 5862080962L, 5869978651L, 5891297818L, 5903848700L,
            5904140174L, 5931294587L, 5964221956L, 5983654523L, 5983753471L, 5994561143L,
            6000582627L, 6001287799L, 6025903944L, 6074830852L, 6108395402L, 6115110768L,
            6135597783L, 6175817126L, 6180394472L, 6188508923L, 6254094947L, 6271031786L,
            6277658932L, 6297860552L, 6326011828L, 6373693377L, 6401027363L, 6433264186L,
            6451891234L, 6507968649L, 6513268158L, 6514802524L, 6523424924L, 6536173556L,
            6545049031L, 6559717847L, 6606876583L, 6609923725L, 6639644540L, 6651640269L,
            6670760749L, 6684986493L, 6703731755L, 6715889959L, 6720229740L, 6732829831L,
            6749492866L, 6765129195L, 6827058708L, 6829119388L, 6845043276L, 6854829938L,
            6872061796L, 6903333095L, 6926984452L, 6947316117L, 7002435197L, 7043862629L,
            7078066115L, 7085776398L, 7104310277L, 7129689557L, 7191651807L, 7224009547L,
            7242296450L, 7243375923L, 7254607307L, 7255466649L, 7273085448L, 7280136256L,
            7293965553L, 7342300216L, 7347120414L, 7357703634L, 7363299295L, 7409259451L,
            7424559477L, 7450316621L, 7458668365L, 7490725809L, 7509628470L, 7519637470L,
            7537361651L, 7552093513L, 7591351660L, 7664959631L, 7708562823L, 7716779743L,
            7747102337L, 7793034911L, 7817256746L, 7825518194L, 7829910989L, 7831448272L,
            7832006200L, 7834356221L, 7852083588L, 7870888707L, 7899152800L, 7912577935L,
            7915901421L, 7944928680L, 7964511972L, 7967849270L, 8017192943L, 8044853035L,
            8096580061L, 8096742229L, 8117852491L, 8135088730L, 8173852075L, 8179125032L,
            8200159552L, 8209194945L, 8218310808L, 8238766847L, 8267738680L, 8271897826L,
            8325327280L, 8343786378L, 8369442459L, 8379482677L, 8384648263L, 8393200797L,
            8398217596L, 8461579295L, 8461610757L, 8480708838L, 8520261592L, 8530086475L,
            8541347308L, 8559682245L, 8575281538L, 8581974293L, 8587904527L, 8623911057L,
            8626758231L, 8635877388L, 8650376846L, 8659978802L, 8667855701L, 8685059305L,
            8687931783L, 8730062402L, 8739532369L, 8743930536L, 8924993066L, 8969605793L,
            8976922282L
    };

    private static final long[] DATES = {
            1382662080L, 1383242400L, 1383264000L, 1389230743L, 1389230743L, 1391104800L,
            1391212533L, 1392832800L, 1392882933L, 1393351200L, 1393401533L, 1393632000L,
            1396720800L, 1398751134L, 1398751134L, 1400140667L, 1403287200L, 1409623100L,
            1409623100L, 1414396667L, 1426969600L, 1426969600L, 1426969600L, 1426969600L,
            1433002389L, 1433002389L, 1433002389L, 1434293556L, 1434293556L, 1434293556L,
            1438356836L, 1438356836L, 1438356836L, 1438356836L, 1439818200L, 1439818200L,
            1442621544L, 1442621544L, 1442621544L, 1444158000L, 1444176000L, 1444273680L,
            1448910000L, 1448928000L, 1450442743L, 1450442743L, 1450442743L, 1450442743L,
            1455763620L, 1455763620L, 1459048280L, 1459048280L, 1465326000L, 1465344000L,
            1466190000L, 1466208000L, 1472677200L, 1473304260L, 1473304260L, 1475301600L,
            1476797367L, 1476797367L, 1479562200L, 1479562200L, 1481828400L, 1481846267L,
            1486624520L, 1486624520L, 1486624520L, 1487635200L, 1488462748L, 1488462748L,
            1488462748L, 1490814000L, 1490918267L, 1496257200L, 1501441200L, 1501459133L,
            1506848400L, 1516084200L, 1518638400L, 1521187200L, 1523822400L, 1531829829L,
            1537472400L, 1539510300L, 1541019600L, 1542304800L, 1545429600L, 1550821640L,
            1560225600L, 1560225600L, 1561951200L, 1568803164L, 1574693313L, 1576957200L,
            1577817000L, 1578848886L, 1580504400L, 1583002800L, 1586342040L, 1588284000L,
            1588310640L, 1590890220L, 1590934320L, 1597360114L, 1600188120L, 1601492400L,
            1604817900L, 1606762800L, 1606813200L, 1609437600L, 1609441200L, 1612119600L,
            1612670965L, 1615402500L, 1618786994L, 1622458800L, 1622576984L, 1623440640L,
            1626933294L, 1632181847L, 1632181847L, 1632181847L, 1633515812L, 1638309600L,
            1638921600L, 1638921600L, 1640352847L, 1642032000L, 1644214800L, 1644214800L,
            1644214800L, 1645050600L, 1645050600L, 1645488000L, 1646006400L, 1646006400L,
            1646952308L, 1646952308L, 1646952308L, 1646952308L, 1646952308L, 1646952308L,
            1646952308L, 1646952308L, 1646952308L, 1646952308L, 1646952308L, 1646952308L,
            1648070198L, 1648070198L, 1648070198L, 1648070198L, 1648070198L, 1648070198L,
            1648070198L, 1648070198L, 1648760400L, 1650844800L, 1651937341L, 1655117056L,
            1655117056L, 1655117056L, 1655117056L, 1655117056L, 1655117056L, 1655117056L,
            1655117056L, 1655936400L, 1655936400L, 1655936400L, 1656460800L, 1658420555L,
            1658420555L, 1658420555L, 1658420555L, 1658420555L, 1658420555L, 1658420555L,
            1658420555L, 1660240800L, 1660240800L, 1660240800L, 1660240800L, 1663140694L,
            1663140694L, 1663140694L, 1663140694L, 1663140694L, 1663140694L, 1663140694L,
            1663140694L, 1664340810L, 1664340810L, 1665192922L, 1665192922L, 1665192922L,
            1665192922L, 1665192922L, 1665192922L, 1666171461L, 1666171461L, 1669999848L,
            1669999848L, 1669999848L, 1669999848L, 1669999848L, 1674059638L, 1674059638L,
            1674059638L, 1674059638L, 1674059638L, 1674059638L, 1674059638L, 1674062782L,
            1674062782L, 1674062782L, 1674062782L, 1677201349L, 1677201349L, 1677201349L,
            1677201349L, 1677201349L, 1677201349L, 1677201349L, 1677201349L, 1682835486L,
            1682835486L, 1682835486L, 1682835486L, 1682835486L, 1682835486L, 1682835486L,
            1682835486L, 1682835486L, 1682835486L, 1682835486L, 1682835486L, 1682835486L,
            1682835486L, 1688115560L, 1688688000L, 1692301478L, 1696817048L, 1696817048L,
            1697855736L, 1697855736L, 1697855736L, 1697855736L, 1697855736L, 1703698200L,
            1703698200L, 1703698200L, 1703698200L, 1703698200L, 1703698200L, 1705174008L,
            1705174008L, 1705174008L, 1705174008L, 1705174008L, 1705174008L, 1705174008L,
            1705174008L, 1705174008L, 1705174008L, 1705174008L, 1705174008L, 1706745600L,
            1707652800L, 1707652800L, 1707652800L, 1707652800L, 1712119200L, 1712119200L,
            1717540200L, 1717540200L, 1717540200L, 1717540200L, 1720211400L, 1720211400L,
            1720211400L, 1721260800L, 1721260800L, 1723727100L, 1723727100L, 1723727100L,
            1723727100L, 1725654960L, 1725654960L, 1725654960L, 1725654960L, 1725654960L,
            1727733600L, 1727827200L, 1727827200L, 1729065600L, 1732991400L, 1734202800L,
            1735686000L, 1737011957L, 1737011957L, 1737011957L, 1737011957L, 1737011957L,
            1737011957L, 1737011957L, 1738419840L, 1738419840L, 1738419840L, 1738419840L,
            1738419840L, 1749729600L, 1749729600L, 1749729600L, 1749729600L, 1750920747L,
            1750920747L, 1750920747L, 1750920747L, 1750920747L, 1750920747L, 1750920747L,
            1750920747L, 1750920747L, 1750920747L, 1750920747L, 1750920747L, 1752019200L,
            1757635200L, 1757917200L, 1757917200L, 1757917200L, 1761286307L, 1761286307L,
            1761286307L, 1761286307L, 1761286307L, 1761286307L, 1761286307L, 1761350400L,
            1764244800L, 1764244800L, 1765526400L, 1765526400L, 1765526400L, 1766790600L,
            1766790600L, 1766790600L, 1766790600L, 1766790600L, 1766790600L, 1778025600L,
            1778025600L, 1779196800L, 1779196800L, 1779196800L, 1779196800L, 1779196800L,
            1779196800L, 1779196800L, 1779196800L, 1779196800L, 1784980800L, 1784980800L,
            1788566400L
    };

    /** New-account id growth after the last reference point (ids per second, measured over the last year of the table). */
    private static final double TAIL_IDS_PER_SECOND = 25.112596;

    private SealAccountInfo() {
    }

    public static String formatId(long id) {
        return id == 0 ? "—" : String.valueOf(id);
    }

    /**
     * Registration can't be later than the oldest profile photo the user has,
     * so the interpolated value is capped by that date when it is known.
     */
    public static String estimateCreationDate(int account, long userId) {
        long time = estimateCreationTime(userId);
        if (time <= 0) {
            return "—";
        }
        long photo = oldestPhotoDate(account, userId);
        if (photo > 0 && photo < time) {
            time = photo;
        }
        return formatMonth(time, userId);
    }

    private static long oldestPhotoDate(int account, long userId) {
        long min = Long.MAX_VALUE;
        try {
            MessagesController controller = MessagesController.getInstance(account);
            TLRPC.UserFull full = controller.getUserFull(userId);
            if (full != null && full.profile_photo != null && full.profile_photo.date > 0) {
                min = full.profile_photo.date;
            }
            MessagesController.DialogPhotos photos = controller.getDialogPhotos(userId);
            if (photos != null && photos.photos != null) {
                for (int a = 0; a < photos.photos.size(); a++) {
                    TLRPC.Photo photo = photos.photos.get(a);
                    if (photo != null && photo.date > 0 && photo.date < min) {
                        min = photo.date;
                    }
                }
            }
        } catch (Throwable ignore) {
        }
        return min == Long.MAX_VALUE ? 0 : min;
    }

    public static String estimateCreationDate(long userId) {
        long time = estimateCreationTime(userId);
        return time <= 0 ? "—" : formatMonth(time, userId);
    }

    public static long estimateCreationTime(long userId) {
        if (userId <= 0) {
            return 0;
        }
        long time;
        if (userId <= IDS[0]) {
            time = DATES[0];
        } else if (userId >= IDS[IDS.length - 1]) {
            time = DATES[DATES.length - 1] + (long) ((userId - IDS[IDS.length - 1]) / TAIL_IDS_PER_SECOND);
            long now = System.currentTimeMillis() / 1000L;
            if (time > now) {
                time = now;
            }
        } else {
            int index = java.util.Arrays.binarySearch(IDS, userId);
            if (index < 0) {
                index = -index - 2;
            }
            if (index >= IDS.length - 1) {
                index = IDS.length - 2;
            }
            long idDelta = IDS[index + 1] - IDS[index];
            long dateDelta = DATES[index + 1] - DATES[index];
            double ratio = idDelta == 0 ? 0 : (double) (userId - IDS[index]) / idDelta;
            time = DATES[index] + (long) (dateDelta * ratio);
        }
        return time;
    }

    /** Month precision: estimates are never more exact than that; ids past the last reference point get a "~". */
    private static String formatMonth(long timeSeconds, long userId) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("LLLL yyyy", Locale.getDefault());
            String text = format.format(new Date(timeSeconds * 1000L));
            return userId > IDS[IDS.length - 1] ? "~" + text : text;
        } catch (Throwable ignore) {
            return "—";
        }
    }

    public static String formatDate(long timeSeconds) {
        try {
            SimpleDateFormat format = new SimpleDateFormat("d MMMM yyyy", Locale.getDefault());
            return format.format(new Date(timeSeconds * 1000L));
        } catch (Throwable ignore) {
            return "—";
        }
    }

    public static boolean hidePhone() {
        return SealGram.pref("hide_phone", false);
    }

    public static void setHidePhone(boolean value) {
        SealGram.setPref("hide_phone", value);
    }

    public static String maskPhone(String phone) {
        if (phone == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder(phone.length());
        for (int a = 0; a < phone.length(); a++) {
            char c = phone.charAt(a);
            if (c >= '0' && c <= '9') {
                builder.append('•');
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }
}
