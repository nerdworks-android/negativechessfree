package com.nerdworks.negativechessfree;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;


public class VirtualPlayerDatabase {


	
	public static final double RATING_NORMALIZATION_SCALE = 1000.0;
	
	public static final double RATING_NORMALIZATION_DERATE = 4.0;
	
	public static int NUM_PLAYER_BINS = 6;
	public static int NUM_VIRTUAL_PLAYERS = 200;
	public static int 	VIRTUAL_PLAYER_LEVEL_BIN_OFFSET = 15;
	
	public ArrayList<VirtualPlayer> playerList = new ArrayList<VirtualPlayer>(VirtualPlayerDatabase.NUM_VIRTUAL_PLAYERS);
	public int highRatingPlayerList;
	public int lowRatingPlayerList;

	public VirtualPlayer virtualMe;
	private VirtualPlayer virtualPlayer;
	
	public VirtualPlayerDatabase(Context context, SharedPreferencesDB myLocalDB) {

		virtualMe = new VirtualPlayer(context);
		SharedPreferences sharedPreferences = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE);
		virtualMe.playerRating = myLocalDB.getSecureOfflineRating(sharedPreferences, 1);
		virtualMe.playerOnlineRating = myLocalDB.getSecureOnlineRating(sharedPreferences, 1);

		virtualPlayer = new VirtualPlayer(virtualMe);playerList.add(virtualPlayer);

		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Magnus Carlsen";virtualPlayer.playerCountry="NOR";virtualPlayer.playerTag="magnus_carlsen";virtualPlayer.playerRating=2872;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Levon Aronian";virtualPlayer.playerCountry="ARM";virtualPlayer.playerTag="levon_aronian";virtualPlayer.playerRating=2859;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Vladimir Kramnik";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="vladimir_kramnik";virtualPlayer.playerRating=2850;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Veselin Topalov";virtualPlayer.playerCountry="BUL";virtualPlayer.playerTag="veselin_topalov";virtualPlayer.playerRating=2838;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Fabiano Caruana";virtualPlayer.playerCountry="ITA";virtualPlayer.playerTag="fabiano_caruana";virtualPlayer.playerRating=2828;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Alexander Grischuk";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="alexander_grischuk";virtualPlayer.playerRating=2822;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Hikaru Nakamura";virtualPlayer.playerCountry="USA";virtualPlayer.playerTag="hikaru_nakamura";virtualPlayer.playerRating=2813;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Viswanathan Anand";virtualPlayer.playerCountry="IND";virtualPlayer.playerTag="viswanathan_anand";virtualPlayer.playerRating=2800;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Sergey Karjakin";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="sergey_karjakin";virtualPlayer.playerRating=2791;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Boris Gelfand";virtualPlayer.playerCountry="ISR";virtualPlayer.playerTag="boris_gelfand";virtualPlayer.playerRating=2778;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Peter Svidler";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="peter_svidler";virtualPlayer.playerRating=2772;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Leinier Dominguez Perez";virtualPlayer.playerCountry="CUB";virtualPlayer.playerTag="leinier_dominguez_perez";virtualPlayer.playerRating=2763;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Shakhriyar Mamedyarov";virtualPlayer.playerCountry="AZE";virtualPlayer.playerTag="shakhriyar_mamedyarov";virtualPlayer.playerRating=2756;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Michael Adams";virtualPlayer.playerCountry="ENG";virtualPlayer.playerTag="michael_adams";virtualPlayer.playerRating=2747;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Anish Giri";virtualPlayer.playerCountry="NED";virtualPlayer.playerTag="anish_giri";virtualPlayer.playerRating=2738;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Maxime Vachier-Lagrave";virtualPlayer.playerCountry="FRA";virtualPlayer.playerTag="maxime_vachier_lagrave";virtualPlayer.playerRating=2728;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Vassily Ivanchuk";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="vassily_ivanchuk";virtualPlayer.playerRating=2722;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Wesley So";virtualPlayer.playerCountry="PHI";virtualPlayer.playerTag="wesley_so";virtualPlayer.playerRating=2713;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Etienne Bacrot";virtualPlayer.playerCountry="FRA";virtualPlayer.playerTag="etienne_bacrot";virtualPlayer.playerRating=2706;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Nikita Vitiugov";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="nikita_vitiugov";virtualPlayer.playerRating=2694;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Hao Wang";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="hao_wang";virtualPlayer.playerRating=2684;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Pavel Eljanov";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="pavel_eljanov";virtualPlayer.playerRating=2678;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Ian Nepomniachtchi";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="ian_nepomniachtchi";virtualPlayer.playerRating=2666;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Peter Leko";virtualPlayer.playerCountry="HUN";virtualPlayer.playerTag="peter_leko";virtualPlayer.playerRating=2653;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Dmitry Jakovenko";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="dmitry_jakovenko";virtualPlayer.playerRating=2644;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Anton Korobov";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="anton_korobov";virtualPlayer.playerRating=2634;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Alexander Morozevich";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="alexander_morozevich";virtualPlayer.playerRating=2625;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Ruslan Ponomariov";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="ruslan_ponomariov";virtualPlayer.playerRating=2619;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Liren Ding";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="liren_ding";virtualPlayer.playerRating=2613;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Vladimir Malakhov";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="vladimir_malakhov";virtualPlayer.playerRating=2603;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Yue Wang";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="yue_wang";virtualPlayer.playerRating=2597;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Radoslaw Wojtaszek";virtualPlayer.playerCountry="POL";virtualPlayer.playerTag="radoslaw_wojtaszek";virtualPlayer.playerRating=2591;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Evgeny Tomashevsky";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="evgeny_tomashevsky";virtualPlayer.playerRating=2578;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Teimour Radjabov";virtualPlayer.playerCountry="AZE";virtualPlayer.playerTag="teimour_radjabov";virtualPlayer.playerRating=2572;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="P Harikrishna";virtualPlayer.playerCountry="IND";virtualPlayer.playerTag="p_harikrishna";virtualPlayer.playerRating=2559;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Alexei Shirov";virtualPlayer.playerCountry="LAT";virtualPlayer.playerTag="alexei_shirov";virtualPlayer.playerRating=2553;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Alexander Moiseenko";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="alexander_moiseenko";virtualPlayer.playerRating=2541;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Liem Le Quang";virtualPlayer.playerCountry="VIE";virtualPlayer.playerTag="liem_le_quang";virtualPlayer.playerRating=2531;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Dmitry Andreikin";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="dmitry_andreikin";virtualPlayer.playerRating=2519;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Laurent Fressinet";virtualPlayer.playerCountry="FRA";virtualPlayer.playerTag="laurent_fressinet";virtualPlayer.playerRating=2509;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Gata Kamsky";virtualPlayer.playerCountry="USA";virtualPlayer.playerTag="gata_kamsky";virtualPlayer.playerRating=2497;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Zoltan Almasi";virtualPlayer.playerCountry="HUN";virtualPlayer.playerTag="zoltan_almasi";virtualPlayer.playerRating=2491;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Francisco Vallejo Pons";virtualPlayer.playerCountry="ESP";virtualPlayer.playerTag="francisco_vallejo_pons";virtualPlayer.playerRating=2481;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Baadur Jobava";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="baadur_jobava";virtualPlayer.playerRating=2475;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Alexander Areshchenko";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="alexander_areshchenko";virtualPlayer.playerRating=2463;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Sergei Rublevsky";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="sergei_rublevsky";virtualPlayer.playerRating=2453;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Yuriy Kryvoruchko";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="yuriy_kryvoruchko";virtualPlayer.playerRating=2447;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Arkadij Naiditsch";virtualPlayer.playerCountry="GER";virtualPlayer.playerTag="arkadij_naiditsch";virtualPlayer.playerRating=2434;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="David Navara";virtualPlayer.playerCountry="CZE";virtualPlayer.playerTag="david_navara";virtualPlayer.playerRating=2428;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Xiangzhi Bu";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="xiangzhi_bu";virtualPlayer.playerRating=2419;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Denis Khismatullin";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="denis_khismatullin";virtualPlayer.playerRating=2409;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Ernesto Inarkiev";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="ernesto_inarkiev";virtualPlayer.playerRating=2397;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Rustam Kasimdzhanov";virtualPlayer.playerCountry="UZB";virtualPlayer.playerTag="rustam_kasimdzhanov";virtualPlayer.playerRating=2388;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Chao b Li";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="chao_b_li";virtualPlayer.playerRating=2378;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Judit Polgar";virtualPlayer.playerCountry="HUN";virtualPlayer.playerTag="judit_polgar";virtualPlayer.playerRating=2372;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Liviu-Dieter Nisipeanu";virtualPlayer.playerCountry="ROU";virtualPlayer.playerTag="liviu_dieter_nisipeanu";virtualPlayer.playerRating=2363;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Maxim Matlakov";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="maxim_matlakov";virtualPlayer.playerRating=2356;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Evgeny Alekseev";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="evgeny_alekseev";virtualPlayer.playerRating=2350;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Alexander Riazantsev";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="alexander_riazantsev";virtualPlayer.playerRating=2338;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Nigel Short";virtualPlayer.playerCountry="ENG";virtualPlayer.playerTag="nigel_short";virtualPlayer.playerRating=2325;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Luke McShane";virtualPlayer.playerCountry="ENG";virtualPlayer.playerTag="luke_mcshane";virtualPlayer.playerRating=2319;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Vladimir Akopian";virtualPlayer.playerCountry="ARM";virtualPlayer.playerTag="vladimir_akopian";virtualPlayer.playerRating=2313;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Viktor Laznicka";virtualPlayer.playerCountry="CZE";virtualPlayer.playerTag="viktor_laznicka";virtualPlayer.playerRating=2306;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Maxim Rodshtein";virtualPlayer.playerCountry="ISR";virtualPlayer.playerTag="maxim_rodshtein";virtualPlayer.playerRating=2294;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Ferenc Berkes";virtualPlayer.playerCountry="HUN";virtualPlayer.playerTag="ferenc_berkes";virtualPlayer.playerRating=2288;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Julio Granda Zuniga";virtualPlayer.playerCountry="PER";virtualPlayer.playerTag="julio_granda_zuniga";virtualPlayer.playerRating=2281;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Richard Rapport";virtualPlayer.playerCountry="HUN";virtualPlayer.playerTag="richard_rapport";virtualPlayer.playerRating=2269;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Loek Van Wely";virtualPlayer.playerCountry="NED";virtualPlayer.playerTag="loek_van_wely";virtualPlayer.playerRating=2263;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Alexander Onischuk";virtualPlayer.playerCountry="USA";virtualPlayer.playerTag="alexander_onischuk";virtualPlayer.playerRating=2250;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Andrei Volokitin";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="andrei_volokitin";virtualPlayer.playerRating=2238;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Sergei Movsesian";virtualPlayer.playerCountry="ARM";virtualPlayer.playerTag="sergei_movsesian";virtualPlayer.playerRating=2225;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Lazaro Bruzon Batista";virtualPlayer.playerCountry="CUB";virtualPlayer.playerTag="lazaro_bruzon_batista";virtualPlayer.playerRating=2213;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Krishnan Sasikiran";virtualPlayer.playerCountry="IND";virtualPlayer.playerTag="krishnan_sasikiran";virtualPlayer.playerRating=2200;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Aleksey Dreev";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="aleksey_dreev";virtualPlayer.playerRating=2188;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Ivan Cheparinov";virtualPlayer.playerCountry="BUL";virtualPlayer.playerTag="ivan_cheparinov";virtualPlayer.playerRating=2178;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Andrei Istratescu";virtualPlayer.playerCountry="FRA";virtualPlayer.playerTag="andrei_istratescu";virtualPlayer.playerRating=2169;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Gabriel Sargissian";virtualPlayer.playerCountry="ARM";virtualPlayer.playerTag="gabriel_sargissian";virtualPlayer.playerRating=2156;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Boris Grachev";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="boris_grachev";virtualPlayer.playerRating=2144;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Bassem Amin";virtualPlayer.playerCountry="EGY";virtualPlayer.playerTag="bassem_amin";virtualPlayer.playerRating=2134;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Yangyi Yu";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="yangyi_yu";virtualPlayer.playerRating=2128;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Bartosz Socko";virtualPlayer.playerCountry="POL";virtualPlayer.playerTag="bartosz_socko";virtualPlayer.playerRating=2116;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Emil Sutovsky";virtualPlayer.playerCountry="ISR";virtualPlayer.playerTag="emil_sutovsky";virtualPlayer.playerRating=2103;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Ivan Saric";virtualPlayer.playerCountry="CRO";virtualPlayer.playerTag="ivan_saric";virtualPlayer.playerRating=2097;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Sergei Zhigalko";virtualPlayer.playerCountry="BLR";virtualPlayer.playerTag="sergei_zhigalko";virtualPlayer.playerRating=2091;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Romain Edouard";virtualPlayer.playerCountry="FRA";virtualPlayer.playerTag="romain_edouard";virtualPlayer.playerRating=2078;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Viktor Bologan";virtualPlayer.playerCountry="MDA";virtualPlayer.playerTag="viktor_bologan";virtualPlayer.playerRating=2072;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Rauf Mamedov";virtualPlayer.playerCountry="AZE";virtualPlayer.playerTag="rauf_mamedov";virtualPlayer.playerRating=2059;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Aleksandr Shimanov";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="aleksandr_shimanov";virtualPlayer.playerRating=2053;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Hua Ni";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="hua_ni";virtualPlayer.playerRating=2041;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Sanan Sjugirov";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="sanan_sjugirov";virtualPlayer.playerRating=2028;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Kiril Georgiev";virtualPlayer.playerCountry="BUL";virtualPlayer.playerTag="kiril_georgiev";virtualPlayer.playerRating=2022;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Viktor Erdos";virtualPlayer.playerCountry="HUN";virtualPlayer.playerTag="viktor_erdos";virtualPlayer.playerRating=2016;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Luka Lenic";virtualPlayer.playerCountry="SLO";virtualPlayer.playerTag="luka_lenic";virtualPlayer.playerRating=2006;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Igor Lysyj";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="igor_lysyj";virtualPlayer.playerRating=1997;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Mikheil Mchedlishvili";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="mikheil_mchedlishvili";virtualPlayer.playerRating=1991;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Tigran Gharamian";virtualPlayer.playerCountry="FRA";virtualPlayer.playerTag="tigran_gharamian";virtualPlayer.playerRating=1978;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Zahar Efimenko";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="zahar_efimenko";virtualPlayer.playerRating=1972;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Csaba Balogh";virtualPlayer.playerCountry="HUN";virtualPlayer.playerTag="csaba_balogh";virtualPlayer.playerRating=1966;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Alexander Motylev";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="alexander_motylev";virtualPlayer.playerRating=1959;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Ivan Popov";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="ivan_popov";virtualPlayer.playerRating=1953;virtualPlayer.playerGender=VirtualPlayer.GENDER_MALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Yifan Hou";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="yifan_hou";virtualPlayer.playerRating=1947;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Humpy Koneru";virtualPlayer.playerCountry="IND";virtualPlayer.playerTag="humpy_koneru";virtualPlayer.playerRating=1934;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Anna Muzychuk";virtualPlayer.playerCountry="SLO";virtualPlayer.playerTag="anna_muzychuk";virtualPlayer.playerRating=1922;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Xue Zhao";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="xue_zhao";virtualPlayer.playerRating=1909;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Nana Dzagnidze";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="nana_dzagnidze";virtualPlayer.playerRating=1897;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Kateryna Lagno";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="kateryna_lagno";virtualPlayer.playerRating=1888;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Bela Khotenashvili";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="bela_khotenashvili";virtualPlayer.playerRating=1881;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Alexandra Kosteniuk";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="alexandra_kosteniuk";virtualPlayer.playerRating=1872;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Wenjun Ju";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="wenjun_ju";virtualPlayer.playerRating=1866;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Viktorija Cmilyte";virtualPlayer.playerCountry="LTU";virtualPlayer.playerTag="viktorija_cmilyte";virtualPlayer.playerRating=1853;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Nadezhda Kosintseva";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="nadezhda_kosintseva";virtualPlayer.playerRating=1847;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Pia Cramling";virtualPlayer.playerCountry="SWE";virtualPlayer.playerTag="pia_cramling";virtualPlayer.playerRating=1838;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Trang Hoang Thanh";virtualPlayer.playerCountry="HUN";virtualPlayer.playerTag="trang_hoang_thanh";virtualPlayer.playerRating=1831;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Valentina Gunina";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="valentina_gunina";virtualPlayer.playerRating=1825;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Mariya Muzychuk";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="mariya_muzychuk";virtualPlayer.playerRating=1816;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Lufei Ruan";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="lufei_ruan";virtualPlayer.playerRating=1803;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Marie Sebag";virtualPlayer.playerCountry="FRA";virtualPlayer.playerTag="marie_sebag";virtualPlayer.playerRating=1791;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Anna Ushenina";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="anna_ushenina";virtualPlayer.playerRating=1778;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Tatiana Kosintseva";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="tatiana_kosintseva";virtualPlayer.playerRating=1766;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Natalija Pogonina";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="natalija_pogonina";virtualPlayer.playerRating=1759;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Irina Krush";virtualPlayer.playerCountry="USA";virtualPlayer.playerTag="irina_krush";virtualPlayer.playerRating=1747;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Dronavalli Harika";virtualPlayer.playerCountry="IND";virtualPlayer.playerTag="dronavalli_harika";virtualPlayer.playerRating=1741;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Antoaneta Stefanova";virtualPlayer.playerCountry="BUL";virtualPlayer.playerTag="antoaneta_stefanova";virtualPlayer.playerRating=1731;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Qian Huang";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="qian_huang";virtualPlayer.playerRating=1725;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Zhongyi Tan";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="zhongyi_tan";virtualPlayer.playerRating=1713;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Chen Zhu";virtualPlayer.playerCountry="QAT";virtualPlayer.playerTag="chen_zhu";virtualPlayer.playerRating=1700;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Anna Zatonskih";virtualPlayer.playerCountry="USA";virtualPlayer.playerTag="anna_zatonskih";virtualPlayer.playerRating=1691;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Elina Danielian";virtualPlayer.playerCountry="ARM";virtualPlayer.playerTag="elina_danielian";virtualPlayer.playerRating=1678;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Lilit Mkrtchian";virtualPlayer.playerCountry="ARM";virtualPlayer.playerTag="lilit_mkrtchian";virtualPlayer.playerRating=1672;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Elisabeth Paehtz";virtualPlayer.playerCountry="GER";virtualPlayer.playerTag="elisabeth_paehtz";virtualPlayer.playerRating=1659;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Alisa Galliamova";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="alisa_galliamova";virtualPlayer.playerRating=1647;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Nino Khurtsidze";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="nino_khurtsidze";virtualPlayer.playerRating=1638;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Salome Melia";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="salome_melia";virtualPlayer.playerRating=1631;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Eva Moser";virtualPlayer.playerCountry="AUT";virtualPlayer.playerTag="eva_moser";virtualPlayer.playerRating=1622;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Anastasia Bodnaruk";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="anastasia_bodnaruk";virtualPlayer.playerRating=1613;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Qi Guo";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="qi_guo";virtualPlayer.playerRating=1603;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Natalia Zhukova";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="natalia_zhukova";virtualPlayer.playerRating=1594;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Monika Socko";virtualPlayer.playerCountry="POL";virtualPlayer.playerTag="monika_socko";virtualPlayer.playerRating=1584;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Almira Skripchenko";virtualPlayer.playerCountry="FRA";virtualPlayer.playerTag="almira_skripchenko";virtualPlayer.playerRating=1575;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Sachdev Tania";virtualPlayer.playerCountry="IND";virtualPlayer.playerTag="sachdev_tania";virtualPlayer.playerRating=1563;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Ekaterina Atalik";virtualPlayer.playerCountry="TUR";virtualPlayer.playerTag="ekaterina_atalik";virtualPlayer.playerRating=1550;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Harriet Hunt";virtualPlayer.playerCountry="ENG";virtualPlayer.playerTag="harriet_hunt";virtualPlayer.playerRating=1538;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Olga Girya";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="olga_girya";virtualPlayer.playerRating=1528;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Batkhuyag Munguntuul";virtualPlayer.playerCountry="MGL";virtualPlayer.playerTag="batkhuyag_munguntuul";virtualPlayer.playerRating=1519;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Corina-Isabela Peptan";virtualPlayer.playerCountry="ROU";virtualPlayer.playerTag="corina_isabela_peptan";virtualPlayer.playerRating=1509;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Yang Shen";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="yang_shen";virtualPlayer.playerRating=1500;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Alina Kashlinskaya";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="alina_kashlinskaya";virtualPlayer.playerRating=1488;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Lela Javakhishvili";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="lela_javakhishvili";virtualPlayer.playerRating=1481;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Yixin Ding";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="yixin_ding";virtualPlayer.playerRating=1472;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Aleksandra Goryachkina";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="aleksandra_goryachkina";virtualPlayer.playerRating=1466;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Nino Batsiashvili";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="nino_batsiashvili";virtualPlayer.playerRating=1453;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Deysi Cori";virtualPlayer.playerCountry="PER";virtualPlayer.playerTag="deysi_cori";virtualPlayer.playerRating=1447;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Ekaterina Kovalevskaya";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="ekaterina_kovalevskaya";virtualPlayer.playerRating=1438;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Elena Zaiatz";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="elena_zaiatz";virtualPlayer.playerRating=1425;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Olga Alexandrova";virtualPlayer.playerCountry="ESP";virtualPlayer.playerTag="olga_alexandrova";virtualPlayer.playerRating=1416;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Jovanka Houska";virtualPlayer.playerCountry="ENG";virtualPlayer.playerTag="jovanka_houska";virtualPlayer.playerRating=1409;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Joanna Majdan-Gajewska";virtualPlayer.playerCountry="POL";virtualPlayer.playerTag="joanna_majdan_gajewska";virtualPlayer.playerRating=1397;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Irina Turova";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="irina_turova";virtualPlayer.playerRating=1391;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Natasa Bojkovic";virtualPlayer.playerCountry="SRB";virtualPlayer.playerTag="natasa_bojkovic";virtualPlayer.playerRating=1378;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Eesha Karavade";virtualPlayer.playerCountry="IND";virtualPlayer.playerTag="eesha_karavade";virtualPlayer.playerRating=1372;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Mary Ann Gomes";virtualPlayer.playerCountry="IND";virtualPlayer.playerTag="mary_ann_gomes";virtualPlayer.playerRating=1363;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Nastassia Ziaziulkina";virtualPlayer.playerCountry="BLR";virtualPlayer.playerTag="nastassia_ziaziulkina";virtualPlayer.playerRating=1353;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Anastasia Savina";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="anastasia_savina";virtualPlayer.playerRating=1344;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Sopiko Guramishvili";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="sopiko_guramishvili";virtualPlayer.playerRating=1338;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Baira Kovanova";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="baira_kovanova";virtualPlayer.playerRating=1328;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Iweta Rajlich";virtualPlayer.playerCountry="POL";virtualPlayer.playerTag="iweta_rajlich";virtualPlayer.playerRating=1319;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Zhaoqin Peng";virtualPlayer.playerCountry="NED";virtualPlayer.playerTag="zhaoqin_peng";virtualPlayer.playerRating=1306;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Alina L'Ami";virtualPlayer.playerCountry="ROU";virtualPlayer.playerTag="alina_l'ami";virtualPlayer.playerRating=1297;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Xiaowen Zhang";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="xiaowen_zhang";virtualPlayer.playerRating=1284;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Sophie Milliet";virtualPlayer.playerCountry="FRA";virtualPlayer.playerTag="sophie_milliet";virtualPlayer.playerRating=1278;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Karina Szczepkowska-Horowska";virtualPlayer.playerCountry="POL";virtualPlayer.playerTag="karina_szczepkowska_horowska";virtualPlayer.playerRating=1266;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Ruofan Li";virtualPlayer.playerCountry="SIN";virtualPlayer.playerTag="ruofan_li";virtualPlayer.playerRating=1253;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Pin Wang";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="pin_wang";virtualPlayer.playerRating=1241;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Jolanta Zawadzka";virtualPlayer.playerCountry="POL";virtualPlayer.playerTag="jolanta_zawadzka";virtualPlayer.playerRating=1231;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Ketevan Arakhamia-Grant";virtualPlayer.playerCountry="SCO";virtualPlayer.playerTag="ketevan_arakhamia_grant";virtualPlayer.playerRating=1219;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Inna Gaponenko";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="inna_gaponenko";virtualPlayer.playerRating=1209;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Marina Guseva";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="marina_guseva";virtualPlayer.playerRating=1200;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Jue Wang";virtualPlayer.playerCountry="CHN";virtualPlayer.playerTag="jue_wang";virtualPlayer.playerRating=1194;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Ana Matnadze";virtualPlayer.playerCountry="ESP";virtualPlayer.playerTag="ana_matnadze";virtualPlayer.playerRating=1181;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Sabrina Vega Gutierrez";virtualPlayer.playerCountry="ESP";virtualPlayer.playerTag="sabrina_vega_gutierrez";virtualPlayer.playerRating=1169;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Tatev Abrahamyan";virtualPlayer.playerCountry="USA";virtualPlayer.playerTag="tatev_abrahamyan";virtualPlayer.playerRating=1163;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Irina Bulmaga";virtualPlayer.playerCountry="ROU";virtualPlayer.playerTag="irina_bulmaga";virtualPlayer.playerRating=1153;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Carolina Lujan";virtualPlayer.playerCountry="ARG";virtualPlayer.playerTag="carolina_lujan";virtualPlayer.playerRating=1144;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Tamar Tsereteli";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="tamar_tsereteli";virtualPlayer.playerRating=1138;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Meri Arabidze";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="meri_arabidze";virtualPlayer.playerRating=1131;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Sopiko Khukhashvili";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="sopiko_khukhashvili";virtualPlayer.playerRating=1122;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Cristina-Adela Foisor";virtualPlayer.playerCountry="ROU";virtualPlayer.playerTag="cristina_adela_foisor";virtualPlayer.playerRating=1116;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Zhansaya Abdumalik";virtualPlayer.playerCountry="KAZ";virtualPlayer.playerTag="zhansaya_abdumalik";virtualPlayer.playerRating=1109;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Tatiana Kononenko";virtualPlayer.playerCountry="UKR";virtualPlayer.playerTag="tatiana_kononenko";virtualPlayer.playerRating=1097;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Maia Lomineishvili";virtualPlayer.playerCountry="GEO";virtualPlayer.playerTag="maia_lomineishvili";virtualPlayer.playerRating=1088;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Subbaraman Vijayalakshmi";virtualPlayer.playerCountry="IND";virtualPlayer.playerTag="subbaraman_vijayalakshmi";virtualPlayer.playerRating=1081;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Irina Vasilevich";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="irina_vasilevich";virtualPlayer.playerRating=1075;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Lisandra Teresa Ordaz Valdes";virtualPlayer.playerCountry="CUB";virtualPlayer.playerTag="lisandra_teresa_ordaz_valdes";virtualPlayer.playerRating=1066;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Zoya Schleining";virtualPlayer.playerCountry="GER";virtualPlayer.playerTag="zoya_schleining";virtualPlayer.playerRating=1053;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Zuzana Stockova";virtualPlayer.playerCountry="SVK";virtualPlayer.playerTag="zuzana_stockova";virtualPlayer.playerRating=1047;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Tatjana Melamed";virtualPlayer.playerCountry="GER";virtualPlayer.playerTag="tatjana_melamed";virtualPlayer.playerRating=1041;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Daria Charochkina";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="daria_charochkina";virtualPlayer.playerRating=1034;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Irina Sudakova";virtualPlayer.playerCountry="RUS";virtualPlayer.playerTag="irina_sudakova";virtualPlayer.playerRating=1025;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Demante Daulyte";virtualPlayer.playerCountry="LTU";virtualPlayer.playerTag="demante_daulyte";virtualPlayer.playerRating=1013;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		virtualPlayer = new VirtualPlayer();virtualPlayer.playerName="Dinara Saduakassova";virtualPlayer.playerCountry="KAZ";virtualPlayer.playerTag="dinara_saduakassova";virtualPlayer.playerRating=1000;virtualPlayer.playerGender=VirtualPlayer.GENDER_FEMALE;playerList.add(virtualPlayer);
		update(context,myLocalDB);

	}
	
	public int getPlayerNegativity(VirtualPlayer vP) {
		/*set player AI strength for entire list, also compute negativity*/
		int playerNegativity=0;
		double Ra = (double) vP.playerRating;
		double Qa = Math.pow(10.0,Ra/ScoreManager.SCALE_RATING);
		double Ea_sum = 0;
		for (int idx=0;idx<playerList.size();idx++) {
			double Rb = (double) playerList.get(idx).playerRating;
			double Qb = Math.pow(10.0,Rb/ScoreManager.SCALE_RATING);
			Ea_sum = Ea_sum + Qa/(Qa+Qb);

			//Globals.postCallFlowLogMsg("VirtualPlayerDatabase.playerStrength("+idx+")="+playerList.get(idx).playerStrength+"\n");

		}
		playerNegativity = (int) (Ea_sum*ScoreManager.NEGATIVITY_EA_SUM_SCALE);

		return(playerNegativity);
		
	}

	public void justForFun() {
		//Does nothing, just to get rid of lint warnings
	}

	public void update(Context context, SharedPreferencesDB myLocalDB) {
		SharedPreferences sharedPreferences = context.getSharedPreferences(Globals.SHAREDPREF_GENERAL,Context.MODE_PRIVATE);
		virtualMe.playerRating = myLocalDB.getSecureOfflineRating(sharedPreferences, 1);
		/*get the max and min ratings of the men and women list in order to be able to derate them for use in updating user score later */
		highRatingPlayerList=0;
		lowRatingPlayerList=10000;
		for (VirtualPlayer vP : playerList) {
			//Globals.postCallFlowLogMsg("VirtualPlayerDataBase-Contructor():men-"+vP.playerTag+"\n");
			if (vP.playerRating < lowRatingPlayerList){
				lowRatingPlayerList = vP.playerRating;
			}
			if (vP.playerRating > highRatingPlayerList){
				highRatingPlayerList = vP.playerRating;
			}
		}

		/*set player AI strength for entire list, also compute negativity*/
		double truePlayerRatingNormFactor = (1-Math.exp(-RATING_NORMALIZATION_DERATE));
		double Ra = (double) virtualMe.playerRating;
		double Qa = Math.pow(10.0,Ra/ScoreManager.SCALE_RATING);
		double Ea_sum = 0;
		for (int idx=0;idx<playerList.size();idx++) {
			int playerRating = playerList.get(idx).playerRating;
			double deratedPlayerRating = RATING_NORMALIZATION_DERATE*(((double) (lowRatingPlayerList-playerRating))/((double) (highRatingPlayerList-lowRatingPlayerList)));
			double truePlayerRatingNorm = (1-Math.exp(deratedPlayerRating))/truePlayerRatingNormFactor;

			playerList.get(idx).playerStrength = (int) (RATING_NORMALIZATION_SCALE*truePlayerRatingNorm); /*This should result in a rating value between 0 and RATING_NORMALIZATION_SCALE*/

			double Rb = (double) playerList.get(idx).playerRating;
			double Qb = Math.pow(10.0,Rb/ScoreManager.SCALE_RATING);
			Ea_sum = Ea_sum + Qa/(Qa+Qb);

		}
		virtualMe.playerNegativity = (int) (Ea_sum*ScoreManager.NEGATIVITY_EA_SUM_SCALE);

		/*calculate player level*/
		double relativeDistance = ((double) (virtualMe.playerRating - Globals.PLAYER_RATING_DEFAULT))/((double) (highRatingPlayerList-Globals.PLAYER_RATING_DEFAULT));
		virtualMe.playerLevel = 1+(int) (((double)Globals.NUM_LEVELS_OF_PLAY)*(1-Math.exp(-relativeDistance))/(1-Math.exp(-1)));
		if (virtualMe.playerLevel <1) {
			virtualMe.playerLevel=1;//Level 1 is the lowest level
		}
		if (virtualMe.playerLevel > Globals.NUM_LEVELS_OF_PLAY) {
			virtualMe.playerLevel=Globals.NUM_LEVELS_OF_PLAY;//Level NUM_LEVELS_OF_PLAY is the highest level
		}

		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogMsg("VirtualPlayerDatabase()|relativeDistance=" + relativeDistance + ",virtualMe.playerRating=" + virtualMe.playerRating +
					",highRatingPlayerList=" + highRatingPlayerList + ",virtualMe.playerLevel=" + virtualMe.playerLevel + ",virtualMe.playerNegativity=" + virtualMe.playerNegativity + "\n");
		}
		/*if database update is requested then sort all the player rankings and put them back in here*/
		sortPlayerRankings();
		if (Globals.isEnabledLogs) {
			Globals.postCallFlowLogWarningMsg("VirtualPlayerDatabase.update, virtualMe.playerRating=" + virtualMe.playerRating);
		}
	}
	
	public void sortPlayerRankings() {

		int[] allRatings = new int[201];
		// put all the ratings into an array
		// First adjust everyone based on playerA's changes
		int id=0;
		for (VirtualPlayer vP : playerList) {
			if (vP.playerTag.compareTo(virtualMe.playerTag) == 0) { // If our player let's update our rank
				vP.playerRating = virtualMe.playerRating;
			}
			allRatings[id] = vP.playerRating;
			id++;
		}

		Arrays.sort(allRatings);

		final ArrayList<VirtualPlayer> playerListTemp = new ArrayList<VirtualPlayer>(VirtualPlayerDatabase.NUM_VIRTUAL_PLAYERS);
		
		for (id=(allRatings.length-1);id>=0;id--) {
			for (VirtualPlayer vP : playerList) {
				if (vP.playerRating == allRatings[id] && !vP.isRankProcessed) {
					vP.playerRank = allRatings.length-id;
					vP.isRankProcessed=true;
					playerListTemp.add(new VirtualPlayer(vP));
				}
			}
		}
		
		playerList.clear();
		for (VirtualPlayer vP : playerListTemp) {
			playerList.add(new VirtualPlayer(vP));
			//Globals.postCallFlowLogMsg("VirtualPlayerDatabase.sortPlayerRankings(rank:" + vP.playerRank + ")::name=" + vP.playerTag + ",rating=" + vP.playerRating + ",strength=" + vP.playerStrength + "\n");

			if (vP.playerRating == virtualMe.playerRating) { // If our player let's update our rank
				virtualMe.playerRank = vP.playerRank;
				if (Globals.isEnabledLogs) {
					Globals.postCallFlowLogMsg("VirtualPlayerDatabase.sortPlayerRankings, found our player, rank = " + virtualMe.playerRank);
				}
			}

		}		
		playerListTemp.clear();
	}
	

	
}
