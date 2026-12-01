/* *********************************************************************************
 * Software License for The Fraunhofer FDK MPEG-H Software
 *
 * Copyright (c) 2020 - 2026 Fraunhofer-Gesellschaft zur Förderung der angewandten
 * Forschung e.V. and Contributors
 * All rights reserved.
 *
 * 1. INTRODUCTION
 *
 * The "Fraunhofer FDK MPEG-H Software" is software that implements the ISO/MPEG
 * MPEG-H 3D Audio standard for digital audio or related system features. Patent
 * licenses for necessary patent claims for the Fraunhofer FDK MPEG-H Software
 * (including those of Fraunhofer), for the use in commercial products and
 * services, may be obtained from the respective patent owners individually and/or
 * from Via LA (www.via-la.com).
 *
 * Fraunhofer supports the development of MPEG-H products and services by offering
 * additional software, documentation, and technical advice. In addition, it
 * operates the MPEG-H Trademark Program to ease interoperability testing of end-
 * products. Please visit www.mpegh.com for more information.
 *
 * 2. COPYRIGHT LICENSE
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted without payment of copyright license fees provided that you
 * satisfy the following conditions:
 *
 * - You must retain the complete text of this software license in redistributions
 * of the Fraunhofer FDK MPEG-H Software or your modifications thereto in source
 * code form.
 *
 * - You must retain the complete text of this software license in the
 * documentation and/or other materials provided with redistributions of
 * the Fraunhofer FDK MPEG-H Software or your modifications thereto in binary form.
 * You must make available free of charge copies of the complete source code of
 * the Fraunhofer FDK MPEG-H Software and your modifications thereto to recipients
 * of copies in binary form.
 *
 * - The name of Fraunhofer may not be used to endorse or promote products derived
 * from the Fraunhofer FDK MPEG-H Software without prior written permission.
 *
 * - You may not charge copyright license fees for anyone to use, copy or
 * distribute the Fraunhofer FDK MPEG-H Software or your modifications thereto.
 *
 * - Your modified versions of the Fraunhofer FDK MPEG-H Software must carry
 * prominent notices stating that you changed the software and the date of any
 * change. For modified versions of the Fraunhofer FDK MPEG-H Software, the term
 * "Fraunhofer FDK MPEG-H Software" must be replaced by the term "Third-Party
 * Modified Version of the Fraunhofer FDK MPEG-H Software".
 *
 * 3. No PATENT LICENSE
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PATENT CLAIMS, including without
 * limitation the patents of Fraunhofer, ARE GRANTED BY THIS SOFTWARE LICENSE.
 * Fraunhofer provides no warranty of patent non-infringement with respect to this
 * software. You may use this Fraunhofer FDK MPEG-H Software or modifications
 * thereto only for purposes that are authorized by appropriate patent licenses.
 *
 * 4. DISCLAIMER
 *
 * This Fraunhofer FDK MPEG-H Software is provided by Fraunhofer on behalf of the
 * copyright holders and contributors "AS IS" and WITHOUT ANY EXPRESS OR IMPLIED
 * WARRANTIES, including but not limited to the implied warranties of
 * merchantability and fitness for a particular purpose. IN NO EVENT SHALL THE
 * COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE for any direct, indirect,
 * incidental, special, exemplary, or consequential damages, including but not
 * limited to procurement of substitute goods or services; loss of use, data, or
 * profits, or business interruption, however caused and on any theory of
 * liability, whether in contract, strict liability, or tort (including
 * negligence), arising in any way out of the use of this software, even if
 * advised of the possibility of such damage.
 *
 * 5. CONTACT INFORMATION
 *
 * Fraunhofer Institute for Integrated Circuits IIS
 * Attention: Division Audio and Media Technologies - MPEG-H FDK
 * Am Wolfsmantel 33
 * 91058 Erlangen, Germany
 * www.iis.fraunhofer.de/amm
 * amm-info@iis.fraunhofer.de
 * *********************************************************************************
 *
 * This file was originally licensed under the Apache 2.0 (see license note below).
 * Fraunhofer has modified this file (2023 - 2026) and all modifications are
 * proprietary licensed and may not be used under Apache-2.0.
 *
 * *********************************************************************************/
// Copyright (C) 2016 The Android Open Source Project
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.
/* *********************************************************************************
 *
 * Modified by Fraunhofer IIS (2023 - 2026):
 * - Adapted namespace
 * - Removed product flavors
 * - Adapted dependencies to project structure
 *
 * *********************************************************************************/

plugins {
    id("media3.android-application")
    id("com.google.android.gms.strict-version-matcher-plugin")
}

android {
    namespace = "androidx.media3.demo.mpegh"

    compileOptions { isCoreLibraryDesugaringEnabled = true }

    buildTypes {
        getByName("release") {
            isShrinkResources = true
            isMinifyEnabled = true
            proguardFiles("proguard-rules.txt", getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    // The demo app isn't indexed, doesn't have translations, and has a
    // banner for AndroidTV that's only in xhdpi density.
    lint.disable += listOf("GoogleAppIndexingWarning", "MissingTranslation", "IconDensities")
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(project(":lib-exoplayer"))
    implementation(project(":lib-exoplayer-dash"))
    implementation(project(":lib-exoplayer-hls"))
    implementation(project(":lib-exoplayer-rtsp"))
    implementation(project(":lib-exoplayer-smoothstreaming"))
    implementation(project(":lib-ui"))
    implementation(project(":lib-datasource-cronet"))
    implementation(project(":lib-exoplayer-ima"))
    implementation(project(":lib-decoder-av1"))
    implementation(project(":lib-decoder-ffmpeg"))
    implementation(project(":lib-decoder-flac"))
    implementation(project(":lib-decoder-opus"))
    implementation(project(":lib-decoder-iamf"))
    implementation(project(":lib-decoder-vp9"))
    implementation(project(":lib-decoder-midi"))
    implementation(project(":lib-decoder-mpegh"))
    implementation(project(":lib-datasource-rtmp"))
}
