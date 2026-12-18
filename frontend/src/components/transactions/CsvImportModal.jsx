import React, { useState, useRef } from 'react';
import { previewCsv, uploadCsv, saveCategoryRules } from '../../api';
import { Upload, FileText, X, CheckCircle2, AlertCircle, Tag } from 'lucide-react';
import { useCategories } from '../../hooks/useCategories';

const CsvImportModal = ({ isOpen, onClose, onImportSuccess }) => {
    const categories = useCategories();
    const fileInputRef = useRef(null);
    const [file, setFile] = useState(null);
    const [step, setStep] = useState('UPLOAD'); // 'UPLOAD' | 'MAP_RULES'
    const [isProcessing, setIsProcessing] = useState(false);
    const [status, setStatus] = useState(null);
    const [message, setMessage] = useState('');

    const [ruleMappings, setRuleMappings] = useState({});

    const userId = localStorage.getItem('userId');

    if (!isOpen) return null;

    const handleFileChange = (selectedFile) => {
        if (!selectedFile) return;
        if (!selectedFile.name.endsWith('.csv')) {
            setStatus('error');
            setMessage('Please select a valid .csv file');
            return;
        }
        setFile(selectedFile);
        setStatus(null);
        setMessage('');
    };

    const handleScanCsv = async () => {
        if (!file) return;

        setIsProcessing(true);
        setStatus(null);

        const formData = new FormData();
        formData.append('file', file);
        formData.append('userId', userId);

        try {
            const parsedDtos = await previewCsv(formData);
            const uncategorized = parsedDtos.filter(item => item.isUncategorized);

            if (uncategorized.length > 0) {
                const initialRules = {};

                uncategorized.forEach(item => {
                    const merchantName = item.effectiveMerchant || item.merchant || item.rawKeyword || "Unknown";
                    const txDto = item.trDto || item.transaction || {};

                    // Determine transaction type (EXPENSE or INCOME)
                    const rawType = (txDto.type || 'EXPENSE').toUpperCase();

                    if (!initialRules[merchantName]) {
                        initialRules[merchantName] = {
                            keyword: merchantName,
                            type: rawType, // FIXED: Store required type ('EXPENSE' or 'INCOME')
                            category: 'NONE' // Only merchants the user picks a category for get a rule
                        };
                    }
                });

                setRuleMappings(initialRules);
                setStep('MAP_RULES');
                setIsProcessing(false);

            } else {
                await executeFullImport();
            }

        } catch (error) {
            setStatus('error');
            setMessage(error.response?.data?.message || 'Failed to analyze CSV file.');
            setIsProcessing(false);
        }
    };

    const handleRuleFieldChange = (merchantKey, field, value) => {
        setRuleMappings(prev => ({
            ...prev,
            [merchantKey]: {
                ...prev[merchantKey],
                [field]: value
            }
        }));
    };

    const handleSaveRulesAndImport = async () => {
        setIsProcessing(true);
        setStatus(null);

        try {
            // Filter out rules where user selected 'NONE' (skip category rule creation)
            const rulesPayload = Object.values(ruleMappings)
                .filter(rule => rule.category && rule.category !== 'NONE')
                .map(rule => ({
                    userId: Number(userId),
                    keyword: rule.keyword.trim(),
                    category: rule.category,
                    type: rule.type // FIXED: Include type in backend payload
                }));

            if (rulesPayload.length > 0) {
                await saveCategoryRules(rulesPayload);
            }

            await executeFullImport();

        } catch (error) {
            console.error('Error saving rules or importing:', error);
            setStatus('error');
            setMessage('Failed to apply rules or complete import.');
            setIsProcessing(false);
        }
    };

    const executeFullImport = async () => {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('userId', userId);

        const result = await uploadCsv(formData);

        setStatus('success');
        setMessage(result?.message || 'Transactions imported successfully!');

        if (onImportSuccess) onImportSuccess();

        // isProcessing stays true until the reset, so the window cannot be closed or used before this runs
        setTimeout(() => {
            handleResetAndClose();
        }, 1500);
    };

    const handleResetAndClose = () => {
        setFile(null);
        setStep('UPLOAD');
        setIsProcessing(false);
        setStatus(null);
        setMessage('');
        setRuleMappings({});
        onClose();
    };

    return (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center p-4">
            <div className="bg-white rounded-xl shadow-2xl w-full max-w-lg overflow-hidden flex flex-col max-h-[85vh]">

                <div className="p-5 border-b border-slate-100 flex justify-between items-center bg-slate-50">
                    <h3 className="font-bold text-slate-800">
                        {step === 'UPLOAD' ? 'Import Bank Statement' : 'Create Category Rules'}
                    </h3>
                    <button
                        onClick={handleResetAndClose}
                        className="text-slate-400 hover:text-slate-600 disabled:opacity-40"
                        disabled={isProcessing}
                    >
                        <X size={18} />
                    </button>
                </div>

                <div className="p-6 space-y-4 overflow-y-auto flex-1">
                    {status === 'error' && (
                        <div className="flex items-center gap-2 p-3 bg-rose-50 text-rose-700 text-sm rounded-lg border border-rose-200">
                            <AlertCircle size={18} className="flex-shrink-0" />
                            <span>{message}</span>
                        </div>
                    )}
                    {status === 'success' && (
                        <div className="flex items-center gap-2 p-3 bg-emerald-50 text-emerald-700 text-sm rounded-lg border border-emerald-200">
                            <CheckCircle2 size={18} className="flex-shrink-0" />
                            <span>{message}</span>
                        </div>
                    )}

                    {step === 'UPLOAD' ? (
                        <div>
                            {!file ? (
                                <div
                                    onClick={() => fileInputRef.current?.click()}
                                    className="border-2 border-dashed border-slate-300 rounded-xl p-8 flex flex-col items-center justify-center hover:border-blue-500 hover:bg-blue-50/50 transition-all cursor-pointer text-center group"
                                >
                                    <Upload size={24} className="text-blue-600 mb-2 group-hover:scale-110 transition-transform" />
                                    <p className="font-semibold text-slate-700 text-sm mb-1">Click to select CSV file</p>
                                    <p className="text-xs text-slate-400">Accepts SEB / Swedbank bank exports</p>
                                    <input
                                        type="file"
                                        ref={fileInputRef}
                                        onChange={(e) => handleFileChange(e.target.files[0])}
                                        accept=".csv"
                                        className="hidden"
                                    />
                                </div>
                            ) : (
                                <div className="flex items-center justify-between p-4 bg-slate-50 rounded-xl border border-slate-200">
                                    <div className="flex items-center gap-3">
                                        <FileText className="text-blue-600" size={24} />
                                        <div>
                                            <p className="text-sm font-medium text-slate-800">{file.name}</p>
                                            <p className="text-xs text-slate-400">{(file.size / 1024).toFixed(1)} KB</p>
                                        </div>
                                    </div>
                                    <button onClick={() => setFile(null)} className="text-slate-400 hover:text-rose-600">
                                        <X size={18} />
                                    </button>
                                </div>
                            )}
                        </div>
                    ) : (
                        <div className="space-y-4">
                            <p className="text-xs text-slate-500">
                                These merchants didn't match existing rules. Choose a category to save a rule, and shorten the keyword to match similar merchants. Any left on <strong>-- Do Not Categorize --</strong> are imported as MISCELLANEOUS or OTHER, and you'll be asked again next time.
                            </p>

                            {categories.status === 'loading' && (
                                <p className="text-sm text-slate-500">Loading categories...</p>
                            )}
                            {categories.status === 'error' && (
                                <div role="alert" className="flex items-center gap-2 p-3 bg-rose-50 text-rose-700 text-sm rounded-lg border border-rose-200">
                                    <AlertCircle size={18} className="flex-shrink-0" />
                                    <span className="flex-1">Could not load categories.</span>
                                    <button type="button" onClick={categories.retry} className="font-semibold hover:underline">
                                        Try again
                                    </button>
                                </div>
                            )}

                            <div className="space-y-3">
                                {Object.entries(ruleMappings).map(([merchant, rule]) => {
                                    const availableCategories = rule.type === 'INCOME' ? categories.income : categories.expense;

                                    return (
                                        <div key={merchant} className="p-3 bg-slate-50 border border-slate-200 rounded-lg space-y-2">
                                            <div className="flex items-center justify-between text-xs font-semibold text-slate-700">
                                                <div className="flex items-center gap-1.5">
                                                    <Tag size={13} className="text-blue-600" />
                                                    <span>Full Raw Text: <code className="bg-slate-200 px-1 py-0.5 rounded">{merchant}</code></span>
                                                </div>
                                                <span className={`text-[10px] px-1.5 py-0.5 rounded font-bold ${rule.type === 'INCOME' ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'}`}>
                                                    {rule.type}
                                                </span>
                                            </div>

                                            <div className="grid grid-cols-2 gap-2">
                                                <div>
                                                    <label className="text-[10px] font-bold text-slate-500 uppercase">Match Keyword</label>
                                                    <input
                                                        type="text"
                                                        value={rule.keyword}
                                                        onChange={(e) => handleRuleFieldChange(merchant, 'keyword', e.target.value)}
                                                        className="w-full text-xs p-2 border border-slate-300 rounded focus:ring-1 focus:ring-blue-500 bg-white"
                                                        placeholder="e.g. IKI or ALUDE"
                                                    />
                                                </div>

                                                <div>
                                                    <label className="text-[10px] font-bold text-slate-500 uppercase">Category</label>
                                                    <select
                                                        value={rule.category}
                                                        onChange={(e) => handleRuleFieldChange(merchant, 'category', e.target.value)}
                                                        disabled={categories.status !== 'ready'}
                                                        className="w-full text-xs p-2 border border-slate-300 rounded focus:ring-1 focus:ring-blue-500 bg-white disabled:bg-slate-100 disabled:text-slate-400"
                                                    >
                                                        {/* Option to skip saving a rule for this merchant */}
                                                        <option value="NONE">-- Do Not Categorize --</option>
                                                        {availableCategories.map(cat => (
                                                            <option key={cat} value={cat}>{cat}</option>
                                                        ))}
                                                    </select>
                                                </div>
                                            </div>
                                        </div>
                                    );
                                })}
                            </div>
                        </div>
                    )}
                </div>

                <div className="p-4 border-t border-slate-100 bg-slate-50 flex justify-end gap-2">
                    <button
                        onClick={handleResetAndClose}
                        className="px-4 py-2 text-sm text-slate-600 hover:text-slate-800"
                        disabled={isProcessing}
                    >
                        Cancel
                    </button>

                    {step === 'UPLOAD' ? (
                        <button
                            onClick={handleScanCsv}
                            disabled={!file || isProcessing}
                            className="px-5 py-2 bg-blue-600 hover:bg-blue-700 disabled:bg-slate-300 text-white font-semibold text-sm rounded-lg"
                        >
                            {isProcessing ? 'Analyzing...' : 'Next'}
                        </button>
                    ) : (
                        <button
                            onClick={handleSaveRulesAndImport}
                            // If categories fail to load, every merchant stays on Do Not Categorize, and the import can still go ahead
                            disabled={isProcessing || categories.status === 'loading'}
                            className="px-5 py-2 bg-emerald-600 hover:bg-emerald-700 disabled:bg-slate-300 text-white font-semibold text-sm rounded-lg"
                        >
                            {isProcessing ? 'Saving & Importing...' : 'Save Rules & Finish'}
                        </button>
                    )}
                </div>

            </div>
        </div>
    );
};

export default CsvImportModal;