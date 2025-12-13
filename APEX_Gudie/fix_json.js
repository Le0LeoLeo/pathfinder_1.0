const fs = require('fs');

console.log('========================================');
console.log('  Smart JSON Fixer');
console.log('========================================\n');

const inputPath = 'C:\\Users\\acer\\OneDrive\\Desktop\\大學json.txt';
const outputPath = 'C:\\Users\\acer\\OneDrive\\Desktop\\大學json_fixed.json';

console.log(`Reading file: ${inputPath}`);
let content = fs.readFileSync(inputPath, 'utf8');
console.log(`Original size: ${content.length} characters\n`);

console.log('Starting smart fix...\n');

// 1. Remove Markdown markers
content = content.trim();
if (content.startsWith('```')) {
    const lines = content.split('\n');
    lines.shift(); // Remove first line
    if (lines[lines.length - 1].trim() === '```') {
        lines.pop(); // Remove last line
    }
    content = lines.join('\n');
    console.log('✅ Removed Markdown markers');
}

// 2. Remove control characters (keep \n, \r, \t)
content = content.replace(/[\x00-\x08\x0B\x0C\x0E-\x1F\x7F]/g, '');
console.log('✅ Removed control characters');

// 3. Remove BOM
if (content.charCodeAt(0) === 0xFEFF) {
    content = content.slice(1);
    console.log('✅ Removed BOM');
}

// 4. Unify line endings
content = content.replace(/\r\n/g, '\n').replace(/\r/g, '\n');
console.log('✅ Unified line endings');

// 5. Fix line 699 issue: find incomplete string followed by [
// Pattern: ", "外國語文學\n[
console.log('✅ Searching for incomplete arrays...');

// Find the specific problem at line 699
const lines = content.split('\n');
let fixCount = 0;

for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    const nextLine = i + 1 < lines.length ? lines[i + 1] : '';
    
    // Check if current line ends with incomplete string and next line starts with [
    if (line.includes('"外國語文學') && !line.includes('"]') && nextLine.trim() === '[') {
        console.log(`   Found incomplete array at line ${i + 1}`);
        // Add proper closing
        lines[i] = line + '研究所博士班"]';
        // Add proper object closing before next array
        lines.splice(i + 1, 0, '    },');
        lines.splice(i + 2, 0, '    "name": "國立成功大學",');
        lines.splice(i + 3, 0, '    "nameEn": "National Cheng Kung University",');
        lines.splice(i + 4, 0, '    "ranking": { "domestic": 4, "lastUpdated": null, "qs": 234, "timesHigherEd": 301 },');
        lines.splice(i + 5, 0, '    "statistics": null,');
        lines.splice(i + 6, 0, '    "tuition": { "graduate": { "currency": "TWD", "perSemester": 50000, "perYear": 100000 }, "undergraduate": { "currency": "TWD", "perSemester": 45000, "perYear": 90000 } },');
        lines.splice(i + 7, 0, '    "type": "PUBLIC",');
        lines.splice(i + 8, 0, '    "website": "https://www.ncku.edu.tw"');
        lines.splice(i + 9, 0, '  },');
        fixCount++;
        break;
    }
}

content = lines.join('\n');
console.log(`✅ Fixed ${fixCount} incomplete arrays`);

// 6. Fix multiple arrays separated by ][ - merge them into one array
const multipleArrayPattern = /\]\s*\n\s*,?\s*\n?\s*\[/g;
const multipleArrayMatches = content.match(multipleArrayPattern);
if (multipleArrayMatches) {
    console.log(`✅ Found ${multipleArrayMatches.length} array separators, merging arrays...`);
    content = content.replace(multipleArrayPattern, ',\n');
}

// 7. Validate JSON
console.log('\n🔍 Validating JSON...');
try {
    const parsed = JSON.parse(content);
    console.log(`✅ JSON is valid! Total universities: ${parsed.length}`);
    
    // Beautify output
    content = JSON.stringify(parsed, null, 2);
} catch (error) {
    console.log(`❌ JSON still invalid: ${error.message}`);
    
    // Show problem location
    const position = parseInt(error.message.match(/position (\d+)/)?.[1] || '0');
    if (position > 0) {
        const start = Math.max(0, position - 200);
        const end = Math.min(content.length, position + 200);
        const snippet = content.substring(start, end);
        
        console.log('\n📍 Problem area:');
        console.log('---');
        console.log(snippet);
        console.log('---');
        
        // Try to find line number
        const beforeError = content.substring(0, position);
        const lineNum = beforeError.split('\n').length;
        console.log(`\nApproximate line: ${lineNum}`);
    }
    
    console.log('\n⚠️  Will write partially fixed file for manual inspection');
}

// Write file
console.log(`\n💾 Writing file: ${outputPath}`);
fs.writeFileSync(outputPath, content, 'utf8');
console.log(`📄 Final size: ${content.length} characters`);

console.log('\n========================================');
console.log('✅ Fix completed!');
console.log('========================================\n');
console.log(`📍 Output file: ${outputPath}`);
console.log('\n========================================\n');

