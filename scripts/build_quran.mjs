import fs from 'fs';
import path from 'path';

const SURAH_NAMES_BN = [
  { no: 1, nameBn: "আল-ফাতিহা", transliterationBn: "আল-ফাতিহা", meaningBn: "সূচনা", startPage: 1, startJuz: 1 },
  { no: 2, nameBn: "আল-বাকারা", transliterationBn: "আল-বাকারা", meaningBn: "গাভী", startPage: 2, startJuz: 1 },
  { no: 3, nameBn: "আলে ইমরান", transliterationBn: "আলে ইমরান", meaningBn: "ইমরানের পরিবার", startPage: 50, startJuz: 3 },
  { no: 4, nameBn: "আন-নিসা", transliterationBn: "আন-নিসা", meaningBn: "নারী", startPage: 77, startJuz: 4 },
  { no: 5, nameBn: "আল-মায়িদাহ", transliterationBn: "আল-মায়িদাহ", meaningBn: "খাদ্য পরিবেশিত টেবিল", startPage: 106, startJuz: 6 },
  { no: 6, nameBn: "আল-আনআম", transliterationBn: "আল-আনআম", meaningBn: "গৃহপালিত পশু", startPage: 128, startJuz: 7 },
  { no: 7, nameBn: "আল-আরাফ", transliterationBn: "আল-আরাফ", meaningBn: "উঁচু স্থানসমূহ", startPage: 151, startJuz: 8 },
  { no: 8, nameBn: "আল-আনফাল", transliterationBn: "আল-আনফাল", meaningBn: "যুদ্ধলব্ধ সম্পদ", startPage: 177, startJuz: 9 },
  { no: 9, nameBn: "আত-তাওবাহ", transliterationBn: "আত-তাওবাহ", meaningBn: "অনুশোচনা", startPage: 187, startJuz: 10 },
  { no: 10, nameBn: "ইউনুস", transliterationBn: "ইউনুস", meaningBn: "ইউনুস (আঃ)", startPage: 208, startJuz: 11 },
  { no: 11, nameBn: "হুদ", transliterationBn: "হুদ", meaningBn: "হুদ (আঃ)", startPage: 221, startJuz: 11 },
  { no: 12, nameBn: "ইউসুফ", transliterationBn: "ইউসুফ", meaningBn: "ইউসুফ (আঃ)", startPage: 235, startJuz: 12 },
  { no: 13, nameBn: "আর-রাদ", transliterationBn: "আর-রাদ", meaningBn: "বজ্রনাদ", startPage: 249, startJuz: 13 },
  { no: 14, nameBn: "ইব্রাহিম", transliterationBn: "ইব্রাহিম", meaningBn: "ইব্রাহিম (আঃ)", startPage: 255, startJuz: 13 },
  { no: 15, nameBn: "আল-হিজর", transliterationBn: "আল-হিজর", meaningBn: "পাথুরে পাহাড়", startPage: 262, startJuz: 14 },
  { no: 16, nameBn: "আন-নাহল", transliterationBn: "আন-নাহল", meaningBn: "মৌমাছি", startPage: 267, startJuz: 14 },
  { no: 17, nameBn: "বনী ইসরাঈল", transliterationBn: "বনী ইসরাঈল (আল-ইসরা)", meaningBn: "ইসরাঈলের বংশধর", startPage: 282, startJuz: 15 },
  { no: 18, nameBn: "আল-কাহফ", transliterationBn: "আল-কাহফ", meaningBn: "গুহা", startPage: 293, startJuz: 15 },
  { no: 19, nameBn: "মারইয়াম", transliterationBn: "মারইয়াম", meaningBn: "মারইয়াম (আঃ)", startPage: 305, startJuz: 16 },
  { no: 20, nameBn: "ত্বা-হা", transliterationBn: "ত্বা-হা", meaningBn: "ত্বা-হা", startPage: 312, startJuz: 16 },
  { no: 21, nameBn: "আল-আম্বিয়া", transliterationBn: "আল-আম্বিয়া", meaningBn: "নবীগণ", startPage: 322, startJuz: 17 },
  { no: 22, nameBn: "আল-হাজ্জ", transliterationBn: "আল-হাজ্জ", meaningBn: "হজ", startPage: 332, startJuz: 17 },
  { no: 23, nameBn: "আল-মুমিনুন", transliterationBn: "আল-মুমিনুন", meaningBn: "বিশ্বাসীগণ", startPage: 342, startJuz: 18 },
  { no: 24, nameBn: "আন-নূর", transliterationBn: "আন-নূর", meaningBn: "আলো", startPage: 350, startJuz: 18 },
  { no: 25, nameBn: "আল-ফুরকান", transliterationBn: "আল-ফুরকান", meaningBn: "সত্য-মিথ্যার পার্থক্যকারী", startPage: 359, startJuz: 18 },
  { no: 26, nameBn: "আশ-শুআরা", transliterationBn: "আশ-শুআরা", meaningBn: "কবিগণ", startPage: 367, startJuz: 19 },
  { no: 27, nameBn: "আন-নামল", transliterationBn: "আন-নামল", meaningBn: "পিঁপড়া", startPage: 377, startJuz: 19 },
  { no: 28, nameBn: "আল-কাসাস", transliterationBn: "আল-কাসাস", meaningBn: "কাহিনী", startPage: 385, startJuz: 20 },
  { no: 29, nameBn: "আল-আনকাবুত", transliterationBn: "আল-আনকাবুত", meaningBn: "মাকড়সা", startPage: 396, startJuz: 20 },
  { no: 30, nameBn: "আর-রূম", transliterationBn: "আর-রূম", meaningBn: "রোমান জাতি", startPage: 404, startJuz: 21 },
  { no: 31, nameBn: "লুকমান", transliterationBn: "লুকমান", meaningBn: "জ্ঞানী লুকমান", startPage: 411, startJuz: 21 },
  { no: 32, nameBn: "আস-সাজদাহ", transliterationBn: "আস-সাজদাহ", meaningBn: "সিজদা", startPage: 415, startJuz: 21 },
  { no: 33, nameBn: "আল-আহযাব", transliterationBn: "আল-আহযাব", meaningBn: "জোটবদ্ধ বাহিনী", startPage: 418, startJuz: 21 },
  { no: 34, nameBn: "সাবা", transliterationBn: "সাবা", meaningBn: "সাবা জাতি", startPage: 428, startJuz: 22 },
  { no: 35, nameBn: "ফাতির", transliterationBn: "ফাতির", meaningBn: "সৃষ্টিকর্তা", startPage: 434, startJuz: 22 },
  { no: 36, nameBn: "ইয়াসীন", transliterationBn: "ইয়াসীন", meaningBn: "ইয়াসীন", startPage: 440, startJuz: 22 },
  { no: 37, nameBn: "আস-সাফফাত", transliterationBn: "আস-সাফফাত", meaningBn: "সারিবদ্ধভাবে দাঁড়ানো", startPage: 446, startJuz: 23 },
  { no: 38, nameBn: "সোয়াদ", transliterationBn: "সোয়াদ", meaningBn: "সোয়াদ", startPage: 453, startJuz: 23 },
  { no: 39, nameBn: "আজ-যুমার", transliterationBn: "আজ-যুমার", meaningBn: "দলবদ্ধ জনতা", startPage: 458, startJuz: 23 },
  { no: 40, nameBn: "গাফির", transliterationBn: "গাফির (আল-মু'মিন)", meaningBn: "ক্ষমাকারী", startPage: 467, startJuz: 24 },
  { no: 41, nameBn: "ফুসসিলাত", transliterationBn: "ফুসসিলাত", meaningBn: "বিশদ বিবরণ", startPage: 477, startJuz: 24 },
  { no: 42, nameBn: "আশ-শুরা", transliterationBn: "আশ-শুরা", meaningBn: "পরামর্শ", startPage: 483, startJuz: 25 },
  { no: 43, nameBn: "আজ-জুখরুফ", transliterationBn: "আজ-জুখরুফ", meaningBn: "স্বর্ণালঙ্কার", startPage: 489, startJuz: 25 },
  { no: 44, nameBn: "আদ-দুখান", transliterationBn: "আদ-দুখান", meaningBn: "ধোঁয়া", startPage: 496, startJuz: 25 },
  { no: 45, nameBn: "আল-জাসিয়াহ", transliterationBn: "আল-জাসিয়াহ", meaningBn: "নতজানু", startPage: 499, startJuz: 25 },
  { no: 46, nameBn: "আল-আহকাফ", transliterationBn: "আল-আহকাফ", meaningBn: "বালির পাহাড়", startPage: 502, startJuz: 26 },
  { no: 47, nameBn: "মুহাম্মদ", transliterationBn: "মুহাম্মদ", meaningBn: "মুহাম্মদ (সাঃ)", startPage: 507, startJuz: 26 },
  { no: 48, nameBn: "আল-ফাতহ", transliterationBn: "আল-ফাতহ", meaningBn: "বিজয়", startPage: 511, startJuz: 26 },
  { no: 49, nameBn: "আল-হুজুরাত", transliterationBn: "আল-হুজুরাত", meaningBn: "বাসগৃহসমূহ", startPage: 515, startJuz: 26 },
  { no: 50, nameBn: "ক্বাফ", transliterationBn: "ক্বাফ", meaningBn: "ক্বাফ", startPage: 518, startJuz: 26 },
  { no: 51, nameBn: "আজ-যারিয়াত", transliterationBn: "আজ-যারিয়াত", meaningBn: "বিক্ষেপকারী বাতাস", startPage: 520, startJuz: 26 },
  { no: 52, nameBn: "আত-তূর", transliterationBn: "আত-তূর", meaningBn: "তূর পর্বত", startPage: 523, startJuz: 27 },
  { no: 53, nameBn: "আন-নাজম", transliterationBn: "আন-নাজম", meaningBn: "নক্ষত্র", startPage: 526, startJuz: 27 },
  { no: 54, nameBn: "আল-ক্বামার", transliterationBn: "আল-ক্বামার", meaningBn: "চন্দ্র", startPage: 528, startJuz: 27 },
  { no: 55, nameBn: "আর-রহমান", transliterationBn: "আর-রহমান", meaningBn: "পরম করুণাময়", startPage: 531, startJuz: 27 },
  { no: 56, nameBn: "আল-ওয়াকিয়াহ", transliterationBn: "আল-ওয়াকিয়াহ", meaningBn: "অবশ্যম্ভাবী ঘটনা", startPage: 534, startJuz: 27 },
  { no: 57, nameBn: "আল-হাদীদ", transliterationBn: "আল-হাদীদ", meaningBn: "লোহা", startPage: 537, startJuz: 27 },
  { no: 58, nameBn: "আল-মুজাদালাহ", transliterationBn: "আল-মুজাদালাহ", meaningBn: "অনুযোগকারিণী", startPage: 542, startJuz: 28 },
  { no: 59, nameBn: "আল-হাশর", transliterationBn: "আল-হাশর", meaningBn: "সমাবেশ / নির্বাসন", startPage: 545, startJuz: 28 },
  { no: 60, nameBn: "আল-মুমতাহানাহ", transliterationBn: "আল-মুমতাহানাহ", meaningBn: "পরীক্ষিতা নারী", startPage: 549, startJuz: 28 },
  { no: 61, nameBn: "আস-সাফ", transliterationBn: "আস-সাফ", meaningBn: "সারিবদ্ধ সৈন্যদল", startPage: 551, startJuz: 28 },
  { no: 62, nameBn: "আল-জুমুআহ", transliterationBn: "আল-জুমুআহ", meaningBn: "শুক্রবার / সম্মেলন", startPage: 553, startJuz: 28 },
  { no: 63, nameBn: "আল-মুনাফিকুন", transliterationBn: "আল-মুনাফিকুন", meaningBn: "কপট বিশ্বাসীগণ", startPage: 554, startJuz: 28 },
  { no: 64, nameBn: "আত-তাগাবুন", transliterationBn: "আত-তাগাবুন", meaningBn: "ক্ষতি ও লাভ প্রকাশ", startPage: 556, startJuz: 28 },
  { no: 65, nameBn: "আত-ত্বালাক", transliterationBn: "আত-ত্বালাক", meaningBn: "তালাক / বিবাহ বিচ্ছেদ", startPage: 558, startJuz: 28 },
  { no: 66, nameBn: "আত-তাহরীম", transliterationBn: "আত-তাহরীম", meaningBn: "নিষিদ্ধকরণ", startPage: 560, startJuz: 28 },
  { no: 67, nameBn: "আল-মুলক", transliterationBn: "আল-মুলক", meaningBn: "সার্বভৌম কর্তৃত্ব", startPage: 562, startJuz: 29 },
  { no: 68, nameBn: "আল-কলম", transliterationBn: "আল-কলম", meaningBn: "কলম", startPage: 564, startJuz: 29 },
  { no: 69, nameBn: "আল-হাক্বক্বাহ", transliterationBn: "আল-হাক্বক্বাহ", meaningBn: "সুনিশ্চিত সত্য", startPage: 566, startJuz: 29 },
  { no: 70, nameBn: "আল-মাআরিজ", transliterationBn: "আল-মাআরিজ", meaningBn: "উন্নয়নের সোপান", startPage: 568, startJuz: 29 },
  { no: 71, nameBn: "নূহ", transliterationBn: "নূহ", meaningBn: "নূহ (আঃ)", startPage: 570, startJuz: 29 },
  { no: 72, nameBn: "আল-জ্বিন", transliterationBn: "আল-জ্বিন", meaningBn: "জ্বিন সম্প্রদায়", startPage: 572, startJuz: 29 },
  { no: 73, nameBn: "আল-মুযযাম্মিল", transliterationBn: "আল-মুযযাম্মিল", meaningBn: "বস্ত্রাচ্ছাদনকারী", startPage: 574, startJuz: 29 },
  { no: 74, nameBn: "আল-মুদ্দাসসির", transliterationBn: "আল-মুদ্দাসসির", meaningBn: "চাদরাবৃত", startPage: 575, startJuz: 29 },
  { no: 75, nameBn: "আল-ক্বিয়ামাহ", transliterationBn: "আল-ক্বিয়ামাহ", meaningBn: "পুনরুত্থান দিবস", startPage: 577, startJuz: 29 },
  { no: 76, nameBn: "আল-ইনসান", transliterationBn: "আল-ইনসান (আদ-দাহর)", meaningBn: "মানবজাতি", startPage: 578, startJuz: 29 },
  { no: 77, nameBn: "আল-মুরসালাত", transliterationBn: "আল-মুরসালাত", meaningBn: "প্রেরিত বাতাস", startPage: 580, startJuz: 29 },
  { no: 78, nameBn: "আন-নাবা", transliterationBn: "আন-নাবা", meaningBn: "মহাসংবাদ", startPage: 582, startJuz: 30 },
  { no: 79, nameBn: "আন-নাযিআত", transliterationBn: "আন-নাযিআত", meaningBn: "উৎপাটনকারী", startPage: 583, startJuz: 30 },
  { no: 80, nameBn: "আবাসা", transliterationBn: "আবাসা", meaningBn: "তিনি ভ্রুকুটি করলেন", startPage: 585, startJuz: 30 },
  { no: 81, nameBn: "আত-তাকভীর", transliterationBn: "আত-তাকভীর", meaningBn: "অন্ধকারাচ্ছন্নকরণ", startPage: 586, startJuz: 30 },
  { no: 82, nameBn: "আল-ইনফিতার", transliterationBn: "আল-ইনফিতার", meaningBn: "বিদীর্ণ হওয়া", startPage: 587, startJuz: 30 },
  { no: 83, nameBn: "আল-মুতাফফিফীন", transliterationBn: "আল-মুতাফফিফীন", meaningBn: "ওজনে কম প্রদানকারী", startPage: 587, startJuz: 30 },
  { no: 84, nameBn: "আল-ইনশিক্বাক্ব", transliterationBn: "আল-ইনশিক্বাক্ব", meaningBn: "খণ্ড-বিখণ্ড হওয়া", startPage: 589, startJuz: 30 },
  { no: 85, nameBn: "আল-বুরূজ", transliterationBn: "আল-বুরূজ", meaningBn: "নক্ষত্রপুঞ্জ", startPage: 590, startJuz: 30 },
  { no: 86, nameBn: "আত-ত্বারিক্ব", transliterationBn: "আত-ত্বারিক্ব", meaningBn: "রাতের আগন্তুক", startPage: 591, startJuz: 30 },
  { no: 87, nameBn: "আল-আলা", transliterationBn: "আল-আলা", meaningBn: "সর্বোচ্চ", startPage: 591, startJuz: 30 },
  { no: 88, nameBn: "আল-গাশিয়াহ", transliterationBn: "আল-গাশিয়াহ", meaningBn: "আচ্ছন্নকারী বিপদ", startPage: 592, startJuz: 30 },
  { no: 89, nameBn: "আল-ফাজর", transliterationBn: "আল-ফাজর", meaningBn: "ভোরবেলা", startPage: 593, startJuz: 30 },
  { no: 90, nameBn: "আল-বালাদ", transliterationBn: "আল-বালাদ", meaningBn: "নগরী", startPage: 594, startJuz: 30 },
  { no: 91, nameBn: "আশ-শামস", transliterationBn: "আশ-শামস", meaningBn: "সূর্য", startPage: 595, startJuz: 30 },
  { no: 92, nameBn: "আল-লাইল", transliterationBn: "আল-লাইল", meaningBn: "রাত", startPage: 595, startJuz: 30 },
  { no: 93, nameBn: "আদ-দুহা", transliterationBn: "আদ-দুহা", meaningBn: "পূর্বাহ্নের রোদ", startPage: 596, startJuz: 30 },
  { no: 94, nameBn: "আল-ইনশিরাহ", transliterationBn: "আল-ইনশিরাহ (আশ-শারহ)", meaningBn: "বক্ষ প্রশস্তকরণ", startPage: 596, startJuz: 30 },
  { no: 95, nameBn: "আত-তীন", transliterationBn: "আত-তীন", meaningBn: "ডুমুর", startPage: 597, startJuz: 30 },
  { no: 96, nameBn: "আল-আলাক্ব", transliterationBn: "আল-আলাক্ব", meaningBn: "রক্তপিণ্ড", startPage: 597, startJuz: 30 },
  { no: 97, nameBn: "আল-ক্বদর", transliterationBn: "আল-ক্বদর", meaningBn: "মহিমান্বিত রাত", startPage: 598, startJuz: 30 },
  { no: 98, nameBn: "আল-বাইয়িনাহ", transliterationBn: "আল-বাইয়িনাহ", meaningBn: "সুস্পষ্ট প্রমাণ", startPage: 598, startJuz: 30 },
  { no: 99, nameBn: "আল-যিলযাল", transliterationBn: "আল-যিলযাল (আজ-যালযালাহ)", meaningBn: "ভূমিকম্প", startPage: 599, startJuz: 30 },
  { no: 100, nameBn: "আল-আদিয়াত", transliterationBn: "আল-আদিয়াত", meaningBn: "অভিযানকারী অশ্ব", startPage: 599, startJuz: 30 },
  { no: 101, nameBn: "আল-ক্বারিয়াহ", transliterationBn: "আল-ক্বারিয়াহ", meaningBn: "মহা সংকট", startPage: 600, startJuz: 30 },
  { no: 102, nameBn: "আত-তাকাসুর", transliterationBn: "আত-তাকাসুর", meaningBn: "প্রাচুর্যের প্রতিযোগিতা", startPage: 600, startJuz: 30 },
  { no: 103, nameBn: "আল-আসর", transliterationBn: "আল-আসর", meaningBn: "সময় / অপরাহ্ন", startPage: 601, startJuz: 30 },
  { no: 104, nameBn: "আল-হুমাযাহ", transliterationBn: "আল-হুমাযাহ", meaningBn: "পরনিন্দাকারী", startPage: 601, startJuz: 30 },
  { no: 105, nameBn: "আল-ফীল", transliterationBn: "আল-ফীল", meaningBn: "হাতি", startPage: 601, startJuz: 30 },
  { no: 106, nameBn: "কুরাইশ", transliterationBn: "কুরাইশ", meaningBn: "কুরাইশ বংশ", startPage: 602, startJuz: 30 },
  { no: 107, nameBn: "আল-মাউন", transliterationBn: "আল-মাউন", meaningBn: "নিত্যব্যবহার্য বস্তু", startPage: 602, startJuz: 30 },
  { no: 108, nameBn: "আল-কাউসার", transliterationBn: "আল-কাউসার", meaningBn: "প্রচুর দান / নহর", startPage: 602, startJuz: 30 },
  { no: 109, nameBn: "আল-কাফিরুন", transliterationBn: "আল-কাফিরুন", meaningBn: "অবিশ্বাসীগণ", startPage: 603, startJuz: 30 },
  { no: 110, nameBn: "আন-নাসর", transliterationBn: "আন-নাসর", meaningBn: "সাহায্য", startPage: 603, startJuz: 30 },
  { no: 111, nameBn: "আল-মাসাদ", transliterationBn: "আল-মাসাদ (আল-লাহাব)", meaningBn: "খেজুরের আঁশযুক্ত রশি / লাহাব", startPage: 603, startJuz: 30 },
  { no: 112, nameBn: "আল-ইখলাস", transliterationBn: "আল-ইখলাস", meaningBn: "একনিষ্ঠতা", startPage: 604, startJuz: 30 },
  { no: 113, nameBn: "আল-ফালাক", transliterationBn: "আল-ফালাক", meaningBn: "প্রভাতকাল", startPage: 604, startJuz: 30 },
  { no: 114, nameBn: "আন-নাস", transliterationBn: "আন-নাস", meaningBn: "মানবজাতি", startPage: 604, startJuz: 30 }
];

const JUZ_META = [
  { juzNumber: 1, nameAr: "الم", startSurah: 1, startAyah: 1, endSurah: 2, endAyah: 141, startSurahNameBn: "আল-ফাতিহা", endSurahNameBn: "আল-বাকারা" },
  { juzNumber: 2, nameAr: "سَيَقُولُ", startSurah: 2, startAyah: 142, endSurah: 2, endAyah: 252, startSurahNameBn: "আল-বাকারা", endSurahNameBn: "আল-বাকারা" },
  { juzNumber: 3, nameAr: "تِلْكَ الرُّسُلُ", startSurah: 2, startAyah: 253, endSurah: 3, endAyah: 92, startSurahNameBn: "আল-বাকারা", endSurahNameBn: "আলে ইমরান" },
  { juzNumber: 4, nameAr: "كُلُّ الطَّعَامِ", startSurah: 3, startAyah: 93, endSurah: 4, endAyah: 23, startSurahNameBn: "আলে ইমরান", endSurahNameBn: "আন-নিসা" },
  { juzNumber: 5, nameAr: "وَالْمُحْصَنَاتُ", startSurah: 4, startAyah: 24, endSurah: 4, endAyah: 147, startSurahNameBn: "আন-নিসা", endSurahNameBn: "আন-নিসা" },
  { juzNumber: 6, nameAr: "لَا يُحِبُّ اللَّهُ", startSurah: 4, startAyah: 148, endSurah: 5, endAyah: 81, startSurahNameBn: "আন-নিসা", endSurahNameBn: "আল-মায়িদাহ" },
  { juzNumber: 7, nameAr: "وَإِذَا سَمِعُوا", startSurah: 5, startAyah: 82, endSurah: 6, endAyah: 110, startSurahNameBn: "আল-মায়িদাহ", endSurahNameBn: "আল-আনআম" },
  { juzNumber: 8, nameAr: "وَلَوْ أَنَّنَا", startSurah: 6, startAyah: 111, endSurah: 7, endAyah: 87, startSurahNameBn: "আল-আনআম", endSurahNameBn: "আল-আরাফ" },
  { juzNumber: 9, nameAr: "قَالَ الْمَلَأُ", startSurah: 7, startAyah: 88, endSurah: 8, endAyah: 40, startSurahNameBn: "আল-আরাফ", endSurahNameBn: "আল-আনফাল" },
  { juzNumber: 10, nameAr: "وَاعْلَمُوا", startSurah: 8, startAyah: 41, endSurah: 9, endAyah: 92, startSurahNameBn: "আল-আনফাল", endSurahNameBn: "আত-তাওবাহ" },
  { juzNumber: 11, nameAr: "يَعْتَذِرُونَ", startSurah: 9, startAyah: 93, endSurah: 11, endAyah: 5, startSurahNameBn: "আত-তাওবাহ", endSurahNameBn: "হুদ" },
  { juzNumber: 12, nameAr: "وَمَا مِنْ دَابَّةٍ", startSurah: 11, startAyah: 6, endSurah: 12, endAyah: 52, startSurahNameBn: "হুদ", endSurahNameBn: "ইউসুফ" },
  { juzNumber: 13, nameAr: "وَمَا أُبَرِّئُ", startSurah: 12, startAyah: 53, endSurah: 14, endAyah: 52, startSurahNameBn: "ইউসুফ", endSurahNameBn: "ইব্রাহিম" },
  { juzNumber: 14, nameAr: "رُبَمَا", startSurah: 15, startAyah: 1, endSurah: 16, endAyah: 128, startSurahNameBn: "আল-হিজর", endSurahNameBn: "আন-নাহল" },
  { juzNumber: 15, nameAr: "سُبْحَانَ الَّذِي", startSurah: 17, startAyah: 1, endSurah: 18, endAyah: 74, startSurahNameBn: "বনী ইসরাঈল", endSurahNameBn: "আল-কাহফ" },
  { juzNumber: 16, nameAr: "قَالَ أَلَمْ", startSurah: 18, startAyah: 75, endSurah: 20, endAyah: 135, startSurahNameBn: "আল-কাহফ", endSurahNameBn: "ত্বা-হা" },
  { juzNumber: 17, nameAr: "اقْتَرَبَ", startSurah: 21, startAyah: 1, endSurah: 22, endAyah: 78, startSurahNameBn: "আল-আম্বিয়া", endSurahNameBn: "আল-হাজ্জ" },
  { juzNumber: 18, nameAr: "قَدْ أَفْلَحَ", startSurah: 23, startAyah: 1, endSurah: 25, endAyah: 20, startSurahNameBn: "আল-মুমিনুন", endSurahNameBn: "আল-ফুরকান" },
  { juzNumber: 19, nameAr: "وَقَالَ الَّذِينَ", startSurah: 25, startAyah: 21, endSurah: 27, endAyah: 55, startSurahNameBn: "আল-ফুরকান", endSurahNameBn: "আন-নামল" },
  { juzNumber: 20, nameAr: "أَمَّنْ خَلَقَ", startSurah: 27, startAyah: 56, endSurah: 29, endAyah: 45, startSurahNameBn: "আন-নামল", endSurahNameBn: "আল-আনকাবুত" },
  { juzNumber: 21, nameAr: "اتْلُ مَا أُوحِيَ", startSurah: 29, startAyah: 46, endSurah: 33, endAyah: 30, startSurahNameBn: "আল-আনকাবুত", endSurahNameBn: "আল-আহযাব" },
  { juzNumber: 22, nameAr: "وَمَنْ يَقْنُتْ", startSurah: 33, startAyah: 31, endSurah: 36, endAyah: 27, startSurahNameBn: "আল-আহযাব", endSurahNameBn: "ইয়াসীন" },
  { juzNumber: 23, nameAr: "وَمَا لِيَ", startSurah: 36, startAyah: 28, endSurah: 39, endAyah: 31, startSurahNameBn: "ইয়াসীন", endSurahNameBn: "আজ-যুমার" },
  { juzNumber: 24, nameAr: "فَمَنْ أَظْلَمُ", startSurah: 39, startAyah: 32, endSurah: 41, endAyah: 46, startSurahNameBn: "আজ-যুমার", endSurahNameBn: "ফুসসিলাত" },
  { juzNumber: 25, nameAr: "إِلَيْهِ يُرَدُّ", startSurah: 41, startAyah: 47, endSurah: 45, endAyah: 37, startSurahNameBn: "ফুসসিলাত", endSurahNameBn: "আল-জাসিয়াহ" },
  { juzNumber: 26, nameAr: "حم", startSurah: 46, startAyah: 1, endSurah: 51, endAyah: 30, startSurahNameBn: "আল-আহকাফ", endSurahNameBn: "আজ-যারিয়াত" },
  { juzNumber: 27, nameAr: "قَالَ فَمَا خَطْبُكُمْ", startSurah: 51, startAyah: 31, endSurah: 57, endAyah: 29, startSurahNameBn: "আজ-যারিয়াত", endSurahNameBn: "আল-হাদীদ" },
  { juzNumber: 28, nameAr: "قَدْ سَمِعَ اللَّهُ", startSurah: 58, startAyah: 1, endSurah: 66, endAyah: 12, startSurahNameBn: "আল-মুজাদালাহ", endSurahNameBn: "আত-তাহরীম" },
  { juzNumber: 29, nameAr: "تَبَارَكَ الَّذِي", startSurah: 67, startAyah: 1, endSurah: 77, endAyah: 50, startSurahNameBn: "আল-মুলক", endSurahNameBn: "আল-মুরসালাত" },
  { juzNumber: 30, nameAr: "عَمَّ", startSurah: 78, startAyah: 1, endSurah: 114, endAyah: 6, startSurahNameBn: "আন-নাবা", endSurahNameBn: "আন-নাস" }
];

async function main() {
  console.log('Fetching Arabic Uthmani text...');
  const resAr = await fetch('https://api.alquran.cloud/v1/quran/quran-uthmani');
  const jsonAr = await resAr.json();

  console.log('Fetching Bengali Muhiuddin Khan translation...');
  const resBn = await fetch('https://api.alquran.cloud/v1/quran/bn.bengali');
  const jsonBn = await resBn.json();

  const outDir = path.resolve('app/src/main/assets/quran');
  const surahsDir = path.resolve(outDir, 'surahs');
  fs.mkdirSync(surahsDir, { recursive: true });

  const surahsMeta = [];
  let totalAyahsCount = 0;

  for (let i = 0; i < 114; i++) {
    const sAr = jsonAr.data.surahs[i];
    const sBn = jsonBn.data.surahs[i];
    const metaBn = SURAH_NAMES_BN[i];

    const revelationType = sAr.revelationType; // "Meccan" or "Medinan"
    const revelationTypeBn = revelationType === "Meccan" ? "মাক্কী" : "মাদানী";

    // Clean Arabic name (remove surah word prefix if needed or keep clean)
    const nameAr = sAr.name.replace(/^\uFEFF/, '').trim();

    surahsMeta.push({
      number: sAr.number,
      nameAr: nameAr,
      nameBn: metaBn.nameBn,
      nameEn: sAr.englishName,
      transliterationBn: metaBn.transliterationBn,
      meaningBn: metaBn.meaningBn,
      totalAyahs: sAr.ayahs.length,
      revelationType: revelationType,
      revelationTypeBn: revelationTypeBn,
      startPage: metaBn.startPage,
      startJuz: metaBn.startJuz
    });

    const ayahs = [];
    for (let j = 0; j < sAr.ayahs.length; j++) {
      const aAr = sAr.ayahs[j];
      const aBn = sBn.ayahs[j];

      // Strip BOM and clean whitespace
      const cleanAr = aAr.text.replace(/^\uFEFF/, '').trim();
      const cleanBn = aBn.text.replace(/^\uFEFF/, '').trim();

      ayahs.push({
        number: aAr.number,
        numberInSurah: aAr.numberInSurah,
        textAr: cleanAr,
        textBn: cleanBn,
        juz: aAr.juz,
        page: aAr.page,
        sajda: Boolean(aAr.sajda)
      });
      totalAyahsCount++;
    }

    const surahDetail = {
      number: sAr.number,
      nameAr: nameAr,
      nameBn: metaBn.nameBn,
      nameEn: sAr.englishName,
      transliterationBn: metaBn.transliterationBn,
      meaningBn: metaBn.meaningBn,
      totalAyahs: sAr.ayahs.length,
      revelationType: revelationType,
      revelationTypeBn: revelationTypeBn,
      startPage: metaBn.startPage,
      ayahs: ayahs
    };

    fs.writeFileSync(path.join(surahsDir, `${sAr.number}.json`), JSON.stringify(surahDetail), 'utf8');
  }

  fs.writeFileSync(path.join(outDir, 'surahs_meta.json'), JSON.stringify(surahsMeta), 'utf8');
  fs.writeFileSync(path.join(outDir, 'juz_meta.json'), JSON.stringify(JUZ_META), 'utf8');

  console.log(`Successfully generated Quran assets!`);
  console.log(`Surahs: ${surahsMeta.length}, Ayahs: ${totalAyahsCount}`);
}

main().catch(err => {
  console.error(err);
  process.exit(1);
});
