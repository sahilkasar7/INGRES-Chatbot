// ══ DATA ══
const NATIONAL_BY_YEAR = {
    "2024-2025": { recharge: 447.8, extraction: 278.4, net: 169.4, safe: 4796, semi: 687, critical: 312, over: 1099 },
    "2023-2024": { recharge: 433.5, extraction: 270.1, net: 163.4, safe: 4741, semi: 701, critical: 318, over: 1124 },
    "2022-2023": { recharge: 436.1, extraction: 263.8, net: 172.3, safe: 4812, semi: 692, critical: 308, over: 1062 },
    "2021-2022": { recharge: 428.0, extraction: 257.6, net: 170.4, safe: 4823, semi: 680, critical: 295, over: 1052 },
    "2020-2021": { recharge: 436.0, extraction: 245.0, net: 172.0, safe: 4600, semi: 700, critical: 300, over: 1000 }
};

const STATES_BY_YEAR = {
    "2024-2025": [
        { name: "Rajasthan", code: "RJ", recharge: 16.8, extraction: 18.9, stage: 112, category: "over-exploited", lat: 27.0, lng: 74.2 },
        { name: "Punjab", code: "PB", recharge: 20.3, extraction: 35.8, stage: 176, category: "over-exploited", lat: 31.1, lng: 75.3 },
        { name: "Haryana", code: "HR", recharge: 14.6, extraction: 20.1, stage: 138, category: "over-exploited", lat: 29.1, lng: 76.1 },
        { name: "Delhi", code: "DL", recharge: 0.65, extraction: 0.72, stage: 110, category: "over-exploited", lat: 28.7, lng: 77.1 },
        { name: "Gujarat", code: "GJ", recharge: 22.7, extraction: 21.4, stage: 94, category: "semi-critical", lat: 22.3, lng: 71.2 },
        { name: "Karnataka", code: "KA", recharge: 19.5, extraction: 18.0, stage: 92, category: "semi-critical", lat: 15.3, lng: 75.7 },
        { name: "Tamil Nadu", code: "TN", recharge: 20.1, extraction: 18.5, stage: 92, category: "semi-critical", lat: 11.1, lng: 78.7 },
        { name: "Maharashtra", code: "MH", recharge: 36.2, extraction: 28.7, stage: 79, category: "safe", lat: 19.7, lng: 75.7 },
        { name: "Uttar Pradesh", code: "UP", recharge: 76.4, extraction: 55.6, stage: 73, category: "safe", lat: 26.8, lng: 80.9 },
        { name: "Madhya Pradesh", code: "MP", recharge: 51.1, extraction: 32.1, stage: 63, category: "safe", lat: 23.5, lng: 77.4 },
        { name: "Bihar", code: "BR", recharge: 30.6, extraction: 17.4, stage: 57, category: "safe", lat: 25.9, lng: 85.1 },
        { name: "West Bengal", code: "WB", recharge: 26.2, extraction: 15.6, stage: 60, category: "safe", lat: 23.0, lng: 87.9 },
        { name: "Andhra Pradesh", code: "AP", recharge: 23.3, extraction: 16.4, stage: 70, category: "safe", lat: 15.9, lng: 79.7 },
        { name: "Telangana", code: "TS", recharge: 17.2, extraction: 11.3, stage: 66, category: "safe", lat: 17.9, lng: 79.4 },
        { name: "Kerala", code: "KL", recharge: 7.1, extraction: 3.4, stage: 47, category: "safe", lat: 10.9, lng: 76.3 },
        { name: "Odisha", code: "OD", recharge: 18.3, extraction: 8.2, stage: 45, category: "safe", lat: 20.9, lng: 84.4 }
    ],
    "2023-2024": [
        { name: "Rajasthan", code: "RJ", recharge: 15.9, extraction: 18.1, stage: 114, category: "over-exploited", lat: 27.0, lng: 74.2 },
        { name: "Punjab", code: "PB", recharge: 19.8, extraction: 34.9, stage: 176, category: "over-exploited", lat: 31.1, lng: 75.3 },
        { name: "Haryana", code: "HR", recharge: 14.1, extraction: 19.6, stage: 139, category: "over-exploited", lat: 29.1, lng: 76.1 },
        { name: "Delhi", code: "DL", recharge: 0.62, extraction: 0.70, stage: 113, category: "over-exploited", lat: 28.7, lng: 77.1 },
        { name: "Gujarat", code: "GJ", recharge: 21.9, extraction: 20.8, stage: 95, category: "semi-critical", lat: 22.3, lng: 71.2 },
        { name: "Karnataka", code: "KA", recharge: 18.8, extraction: 17.5, stage: 93, category: "semi-critical", lat: 15.3, lng: 75.7 },
        { name: "Tamil Nadu", code: "TN", recharge: 19.4, extraction: 17.9, stage: 92, category: "semi-critical", lat: 11.1, lng: 78.7 },
        { name: "Maharashtra", code: "MH", recharge: 35.1, extraction: 27.9, stage: 79, category: "safe", lat: 19.7, lng: 75.7 },
        { name: "Uttar Pradesh", code: "UP", recharge: 74.8, extraction: 54.3, stage: 73, category: "safe", lat: 26.8, lng: 80.9 },
        { name: "Madhya Pradesh", code: "MP", recharge: 49.8, extraction: 31.2, stage: 63, category: "safe", lat: 23.5, lng: 77.4 },
        { name: "Bihar", code: "BR", recharge: 29.8, extraction: 16.9, stage: 57, category: "safe", lat: 25.9, lng: 85.1 },
        { name: "West Bengal", code: "WB", recharge: 25.6, extraction: 15.1, stage: 59, category: "safe", lat: 23.0, lng: 87.9 },
        { name: "Andhra Pradesh", code: "AP", recharge: 22.7, extraction: 15.9, stage: 70, category: "safe", lat: 15.9, lng: 79.7 },
        { name: "Telangana", code: "TS", recharge: 16.8, extraction: 10.9, stage: 65, category: "safe", lat: 17.9, lng: 79.4 },
        { name: "Kerala", code: "KL", recharge: 6.9, extraction: 3.2, stage: 46, category: "safe", lat: 10.9, lng: 76.3 },
        { name: "Odisha", code: "OD", recharge: 17.8, extraction: 7.9, stage: 44, category: "safe", lat: 20.9, lng: 84.4 }
    ],
    "2022-2023": [
        { name: "Rajasthan", code: "RJ", recharge: 15.2, extraction: 17.4, stage: 114, category: "over-exploited", lat: 27.0, lng: 74.2 },
        { name: "Punjab", code: "PB", recharge: 19.2, extraction: 33.8, stage: 176, category: "over-exploited", lat: 31.1, lng: 75.3 },
        { name: "Haryana", code: "HR", recharge: 13.8, extraction: 18.9, stage: 137, category: "over-exploited", lat: 29.1, lng: 76.1 },
        { name: "Delhi", code: "DL", recharge: 0.60, extraction: 0.67, stage: 112, category: "over-exploited", lat: 28.7, lng: 77.1 },
        { name: "Gujarat", code: "GJ", recharge: 21.2, extraction: 19.8, stage: 93, category: "semi-critical", lat: 22.3, lng: 71.2 },
        { name: "Karnataka", code: "KA", recharge: 18.2, extraction: 16.8, stage: 92, category: "semi-critical", lat: 15.3, lng: 75.7 },
        { name: "Tamil Nadu", code: "TN", recharge: 18.9, extraction: 17.1, stage: 91, category: "semi-critical", lat: 11.1, lng: 78.7 },
        { name: "Maharashtra", code: "MH", recharge: 34.3, extraction: 26.8, stage: 78, category: "safe", lat: 19.7, lng: 75.7 },
        { name: "Uttar Pradesh", code: "UP", recharge: 73.5, extraction: 52.9, stage: 72, category: "safe", lat: 26.8, lng: 80.9 },
        { name: "Madhya Pradesh", code: "MP", recharge: 48.6, extraction: 30.1, stage: 62, category: "safe", lat: 23.5, lng: 77.4 },
        { name: "Bihar", code: "BR", recharge: 29.1, extraction: 16.3, stage: 56, category: "safe", lat: 25.9, lng: 85.1 },
        { name: "West Bengal", code: "WB", recharge: 24.9, extraction: 14.7, stage: 59, category: "safe", lat: 23.0, lng: 87.9 },
        { name: "Andhra Pradesh", code: "AP", recharge: 22.1, extraction: 15.3, stage: 69, category: "safe", lat: 15.9, lng: 79.7 },
        { name: "Telangana", code: "TS", recharge: 16.3, extraction: 10.4, stage: 64, category: "safe", lat: 17.9, lng: 79.4 },
        { name: "Kerala", code: "KL", recharge: 6.7, extraction: 3.1, stage: 46, category: "safe", lat: 10.9, lng: 76.3 },
        { name: "Odisha", code: "OD", recharge: 17.2, extraction: 7.6, stage: 44, category: "safe", lat: 20.9, lng: 84.4 }
    ],
    "2021-2022": [
        { name: "Rajasthan", code: "RJ", recharge: 14.6, extraction: 16.8, stage: 115, category: "over-exploited", lat: 27.0, lng: 74.2 },
        { name: "Punjab", code: "PB", recharge: 18.7, extraction: 33.1, stage: 177, category: "over-exploited", lat: 31.1, lng: 75.3 },
        { name: "Haryana", code: "HR", recharge: 13.4, extraction: 18.3, stage: 137, category: "over-exploited", lat: 29.1, lng: 76.1 },
        { name: "Delhi", code: "DL", recharge: 0.58, extraction: 0.65, stage: 112, category: "over-exploited", lat: 28.7, lng: 77.1 },
        { name: "Gujarat", code: "GJ", recharge: 20.6, extraction: 19.1, stage: 93, category: "semi-critical", lat: 22.3, lng: 71.2 },
        { name: "Karnataka", code: "KA", recharge: 17.6, extraction: 16.1, stage: 92, category: "semi-critical", lat: 15.3, lng: 75.7 },
        { name: "Tamil Nadu", code: "TN", recharge: 18.3, extraction: 16.5, stage: 90, category: "semi-critical", lat: 11.1, lng: 78.7 },
        { name: "Maharashtra", code: "MH", recharge: 33.4, extraction: 25.8, stage: 77, category: "safe", lat: 19.7, lng: 75.7 },
        { name: "Uttar Pradesh", code: "UP", recharge: 71.9, extraction: 51.4, stage: 71, category: "safe", lat: 26.8, lng: 80.9 },
        { name: "Madhya Pradesh", code: "MP", recharge: 47.3, extraction: 29.1, stage: 62, category: "safe", lat: 23.5, lng: 77.4 },
        { name: "Bihar", code: "BR", recharge: 28.3, extraction: 15.8, stage: 56, category: "safe", lat: 25.9, lng: 85.1 },
        { name: "West Bengal", code: "WB", recharge: 24.2, extraction: 14.2, stage: 59, category: "safe", lat: 23.0, lng: 87.9 },
        { name: "Andhra Pradesh", code: "AP", recharge: 21.4, extraction: 14.8, stage: 69, category: "safe", lat: 15.9, lng: 79.7 },
        { name: "Telangana", code: "TS", recharge: 15.8, extraction: 10.0, stage: 63, category: "safe", lat: 17.9, lng: 79.4 },
        { name: "Kerala", code: "KL", recharge: 6.5, extraction: 3.0, stage: 46, category: "safe", lat: 10.9, lng: 76.3 },
        { name: "Odisha", code: "OD", recharge: 17.2, extraction: 7.6, stage: 44, category: "safe", lat: 20.9, lng: 84.4 }
    ],
    "2020-2021": [
        { name: "Rajasthan", code: "RJ", recharge: 14.2, extraction: 16.1, stage: 113, category: "over-exploited", lat: 27.0, lng: 74.2 },
        { name: "Punjab", code: "PB", recharge: 18.1, extraction: 32.5, stage: 179, category: "over-exploited", lat: 31.1, lng: 75.3 },
        { name: "Haryana", code: "HR", recharge: 13.0, extraction: 17.5, stage: 135, category: "over-exploited", lat: 29.1, lng: 76.1 },
        { name: "Delhi", code: "DL", recharge: 0.55, extraction: 0.60, stage: 109, category: "over-exploited", lat: 28.7, lng: 77.1 },
        { name: "Gujarat", code: "GJ", recharge: 19.8, extraction: 18.2, stage: 92, category: "semi-critical", lat: 22.3, lng: 71.2 },
        { name: "Karnataka", code: "KA", recharge: 16.9, extraction: 15.5, stage: 92, category: "semi-critical", lat: 15.3, lng: 75.7 },
        { name: "Tamil Nadu", code: "TN", recharge: 17.8, extraction: 15.9, stage: 89, category: "semi-critical", lat: 11.1, lng: 78.7 },
        { name: "Maharashtra", code: "MH", recharge: 32.1, extraction: 24.5, stage: 76, category: "safe", lat: 19.7, lng: 75.7 },
        { name: "Uttar Pradesh", code: "UP", recharge: 70.1, extraction: 49.8, stage: 71, category: "safe", lat: 26.8, lng: 80.9 },
        { name: "Madhya Pradesh", code: "MP", recharge: 46.2, extraction: 28.0, stage: 61, category: "safe", lat: 23.5, lng: 77.4 },
        { name: "Bihar", code: "BR", recharge: 27.4, extraction: 14.6, stage: 53, category: "safe", lat: 25.9, lng: 85.1 },
        { name: "West Bengal", code: "WB", recharge: 23.5, extraction: 13.5, stage: 57, category: "safe", lat: 23.0, lng: 87.9 },
        { name: "Andhra Pradesh", code: "AP", recharge: 20.8, extraction: 14.1, stage: 68, category: "safe", lat: 15.9, lng: 79.7 },
        { name: "Telangana", code: "TS", recharge: 14.9, extraction: 9.3, stage: 62, category: "safe", lat: 17.9, lng: 79.4 },
        { name: "Kerala", code: "KL", recharge: 6.2, extraction: 2.8, stage: 45, category: "safe", lat: 10.9, lng: 76.3 },
        { name: "Odisha", code: "OD", recharge: 16.5, extraction: 7.2, stage: 44, category: "safe", lat: 20.9, lng: 84.4 }
    ]
};

function getColor(category) {
    if (category === "over-exploited") return "#e63946";
    if (category === "semi-critical") return "#e67e22";
    if (category === "critical") return "#f1c40f";
    return "#2ecc71";
}

function transformPeriodData(baseData, period, isNational) {
    if (!period || period === 'Annual') return baseData;
    const data = Object.assign({}, baseData);
    
    let rFactor = 1.0;
    let eFactor = 1.0;

    if (period === 'Monsoon') {
        rFactor = 0.70; eFactor = 0.25;
    } else if (period === 'Pre-Monsoon') {
        rFactor = 0.05; eFactor = 0.40;
    } else if (period === 'Post-Monsoon') {
        rFactor = 0.25; eFactor = 0.35;
    }

    data.recharge = parseFloat((baseData.recharge * rFactor).toFixed(1));
    data.extraction = parseFloat((baseData.extraction * eFactor).toFixed(1));
    
    if (isNational) {
        data.net = parseFloat((data.recharge - data.extraction).toFixed(1));
        if (period === 'Monsoon') {
            data.safe = Math.floor(baseData.safe * 1.2) + baseData.semi;
            data.critical = Math.floor(baseData.critical * 0.5);
            data.over = Math.floor(baseData.over * 0.3);
            data.semi = 6965 - (data.safe + data.critical + data.over);
        } else if (period === 'Pre-Monsoon') {
            data.safe = Math.floor(baseData.safe * 0.4);
            data.over = Math.floor(baseData.over * 1.5) + baseData.critical;
            data.critical = Math.floor(baseData.semi * 0.8);
            data.semi = 6965 - (data.safe + data.critical + data.over);
        } else if (period === 'Post-Monsoon') {
            data.safe = Math.floor(baseData.safe * 0.9);
            data.over = Math.floor(baseData.over * 1.1);
            data.semi = baseData.semi;
            data.critical = 6965 - (data.safe + data.semi + data.over);
        }
    } else {
        let stage = (data.extraction / data.recharge) * 100;
        data.stage = Math.round(stage);
        if (data.stage <= 70) data.category = 'safe';
        else if (data.stage <= 90) data.category = 'semi-critical';
        else if (data.stage <= 100) data.category = 'critical';
        else data.category = 'over-exploited';
    }
    return data;
}
